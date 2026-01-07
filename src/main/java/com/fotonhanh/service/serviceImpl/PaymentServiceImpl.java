package com.fotonhanh.service.serviceImpl;

import com.fotonhanh.constant.*;
import com.fotonhanh.entity.TransactionEntity;
import com.fotonhanh.entity.UserEntity;
import com.fotonhanh.model.CheckoutResponseDto;
import com.fotonhanh.model.common.BusinessException;
import com.fotonhanh.model.payment.*;
import com.fotonhanh.repository.TransactionRepository;
import com.fotonhanh.repository.UserRepository;
import com.fotonhanh.service.EmailService;
import com.fotonhanh.service.PaymentService;
import com.fotonhanh.service.TransactionService;
import com.fotonhanh.util.CodeByTimeGenerator;
import com.fotonhanh.util.JwtUtil;
import com.fotonhanh.util.RedisKeyUtil;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.payos.PayOS;
import vn.payos.model.v1.payouts.Payout;
import vn.payos.model.v1.payouts.PayoutRequests;
import vn.payos.model.v2.paymentRequests.CreatePaymentLinkRequest;
import vn.payos.model.v2.paymentRequests.CreatePaymentLinkResponse;
import vn.payos.model.v2.paymentRequests.PaymentLinkItem;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class PaymentServiceImpl implements PaymentService {

    private final PayOS payOSReceive;
    private final PayOS payOSSpend;
    private final String REFERENCE_CODE = "PAYOUT_";
    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;
    private final EmailService emailService;
    private final RedisKeyUtil redisKeyUtil;
    private final JwtUtil jwtUtil;
    private final TransactionService transactionService;
    @Value("${spring.mail.urlConfirmPayOutWithDrawMoney}")
    private String confirmPayOutWithDrawMoneyUrl;
    @Value("${payment.returnUrl}")
    private String RETURN_URL;
    @Value("${payment.balance}")
    private String BALANCE_URL;

    private final RedisTemplate<String, Object> redisTemplate;
    private static final Logger logger = LoggerFactory.getLogger(PaymentServiceImpl.class);

    public PaymentServiceImpl(
            @Qualifier("payOSReceive") PayOS payOSReceive,
            @Qualifier("payOSSpend") PayOS payOSSpend,
            TransactionRepository transactionRepository,
            UserRepository userRepository,
            EmailService emailService,
            RedisTemplate<String, Object> redisTemplate,
            JwtUtil jwtUtil,
            TransactionService transactionService, PayOS payOS, RedisKeyUtil redisKeyUtil) {
        this.payOSReceive = payOSReceive;
        this.payOSSpend = payOSSpend;
        this.transactionRepository = transactionRepository;
        this.userRepository = userRepository;
        this.emailService = emailService;
        this.redisTemplate = redisTemplate;
        this.jwtUtil = jwtUtil;
        this.transactionService = transactionService;
        this.redisKeyUtil = redisKeyUtil;
    }

    @PostConstruct
    public void checkBeans() {
        log.info("✅ payOSReceive = {}", payOSReceive);
        log.info("✅ payOSSpend   = {}", payOSSpend);
    }

    public Payout createPayout(PayoutDto payload, String username) {
        try {
            Double balance = userRepository.getFirstByUsername(username).getAccountBalance();
            if (payload.getAmount().doubleValue() > balance) {
                throw new BusinessException("Số dư tài khoản ko đủ");
            }
            List<String> categoryPayOuts = new ArrayList<>();
            categoryPayOuts.add(PayoutEnum.PAYOUT_CATEGORY.getDescription());
            String referenceId = REFERENCE_CODE + (System.currentTimeMillis() / 1000);
            PayoutRequests payoutRequests = PayoutRequests.builder()
                    .referenceId(referenceId)
                    .amount(payload.getAmount())
                    .description(PayoutEnum.PAYOUT_DESCRIPTION.getDescription())
                    .toBin(payload.getToBin())
                    .toAccountNumber(payload.getToAccountNumber())
                    .category(categoryPayOuts)
                    .toAccountNumber(payload.getToAccountNumber())
                    .build();
            return payOSSpend.payouts().create(payoutRequests);
        } catch (Exception e) {
            throw new BusinessException(e.getMessage());
        }
    }

    @Override
    public void sendEmailRequestWithdraw(String username, WithdrawRequestDto dto) {
        UserEntity user = userRepository.getFirstByUsername(username);
        if (user == null) throw new BusinessException("Không tìm thấy người dùng: " + username);

        String token = jwtUtil.generateTokenForPayout(username);

        TransactionEntity transaction = TransactionEntity.builder()
                .paymentMethod(PaymentType.ONLINE_PAYMENT.getValue())
                .amount(dto.getAmount())
                .status(TransactionStatus.PENDING.getValue())
                .bankBin(dto.getBankBin())
                .createdBy(username)
                .toAccountNumber(dto.getAccountNumber())
                .typeOfTransaction(TypeOfTransaction.WITH_DRAW.getValue())
                .build();

        transactionService.saveTransaction(transaction);
        redisTemplate.opsForValue().set("withdraw_token:" + token, transaction.getTransactionId(), Duration.ofHours(2));

        // Nội dung động
        String content = String.format("""
                        <p><b>Người yêu cầu:</b> %s</p>
                        <p><b>Số tiền:</b> %,.0f VND</p>
                        <p><b>Ngân hàng:</b> %s</p>
                        <p><b>Số tài khoản:</b> %s</p>
                        <p><b>Chủ tài khoản:</b> %s</p>
                        <p><b>Thời gian:</b> %s</p>
                        """,
                user.getFullName(),
                dto.getAmount(),
                dto.getBankName(),
                dto.getAccountNumber(),
                dto.getAccountName(),
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"))
        );

        String confirmUrl = confirmPayOutWithDrawMoneyUrl + token;

        Map<String, String> variables = new HashMap<>();
        variables.put("CONTENT", content);
        variables.put("CONFIRM_URL", confirmUrl);

        emailService.sendEmailWithTemplate(
                user.getEmail(),
                EmailEnum.WITHDRAW_MONEY.getMessage(),
                EmailEnum.TEMPALTE_WITHDRAW_MONEY.getMessage(),
                variables
        );


        startWithdrawCountdown(transaction.getTransactionId());
        log.info("✅ Đã gửi email xác nhận rút tiền tới: {}", user.getEmail());
    }

    @Override
    @Transactional
    public CheckoutResponseDto depositMoney(DepositMoneyDto payload, String token) {
        String username = jwtUtil.getUsernameFromToken(token);
//        UserEntity user = userRepository.getFirstByUsername(username);
//        user.setAccountBalance(user.getAccountBalance() + payload.getMoney());
        TransactionEntity transaction = TransactionEntity.builder()
                .amount(payload.getMoney().doubleValue())
                .status(TransactionStatus.PENDING.getValue())
                .typeOfTransaction(TypeOfTransaction.RECHARGE.getValue())
                .paymentMethod(PaymentType.ONLINE_PAYMENT.getValue())
                .build();
        transactionService.saveTransaction(transaction);

        try {
            PaymentLinkItem paymentLinkItem = PaymentLinkItem.builder()
                    .name("Nạp tiền vào hệ thống")
                    .quantity(1)
                    .price(payload.getMoney())
                    .build();
            logger.debug("Payment link: {}", paymentLinkItem.toString());
            CreatePaymentLinkRequest req = CreatePaymentLinkRequest.builder()
                    .orderCode(CodeByTimeGenerator.generateOrderCode())
                    .description("Nạp tiền vào hệ thống")
                    .amount(payload.getMoney())
                    .item(paymentLinkItem)
                    .returnUrl(String.format(BALANCE_URL, transaction.getTransactionId()))
                    .cancelUrl(String.format(BALANCE_URL, transaction.getTransactionId()))
                    .build();
            logger.debug("request payment{}", req.toString());
            CreatePaymentLinkResponse res = payOSReceive.paymentRequests().create(req);
            logger.debug("response payment{}", res.toString());
            return CheckoutResponseDto.builder()
                    .checkoutUrl(res.getCheckoutUrl())
                    .build();
        } catch (Exception e) {
            throw new BusinessException(e.getMessage());
        }
    }

    @Override
    public void changeStatusDepositMoney(ChangeStatusDepositMoneyDto payload, String token) {
        TransactionEntity transaction = transactionService.getFirstById(payload.getTransactionId());
        if(transaction == null) {
            throw new BusinessException("Không tồn tại giao dịch với id: " + payload.getTransactionId());
        }
        if(!transaction.getStatus().equals(TransactionStatus.PENDING.getValue())) {
            return;
        }
        if(payload.getCancel()){
            transaction.setStatus(TransactionStatus.CANCELLED.getValue());
        }else {
            transaction.setStatus(TransactionStatus.COMPLETED.getValue());
            String username = jwtUtil.getUsernameFromToken(token);
            UserEntity user = userRepository.getFirstByUsername(username);
            if(user == null) {
                throw new BusinessException("Không tồn tại người dùng " + username + "trong hệ thống");
            }else {
                user.setAccountBalance(user.getAccountBalance() + transaction.getAmount());
                userRepository.save(user);
            }
        }
        transactionService.saveTransaction(transaction);
    }

    @Transactional(readOnly = true)
    public List<TransactionDto> getAllTransactions(String username) {
        try {
            List<TransactionEntity> entities = transactionService.getAllForCustomer(username);
            return entities.stream().map(tx -> TransactionDto.builder()
                    .id(tx.getTransactionId())
                    .amount(tx.getAmount())
                    .paymentMethod(tx.getPaymentMethod())
                    .status(tx.getStatus())
                    .bankName(tx.getBankName())
                    .bankBin(tx.getBankBin())
                    .createdAt(tx.getCreatedAt())
                    .typeOfTransaction(tx.getTypeOfTransaction())
                    .build()
            ).toList();

        } catch (Exception e) {
            log.error("Lỗi khi lấy danh sách giao dịch: {}", e.getMessage());
            throw new BusinessException("Không thể lấy danh sách giao dịch");
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void confirmWithdraw(String token) {
        jwtUtil.validatePayoutToken(token);
        String username = jwtUtil.getUsernameFromToken(token);

        Object txIdObj = redisTemplate.opsForValue().get("withdraw_token:" + token);


        if (txIdObj == null) {
            throw new BusinessException("Giao dịch không tồn tại hoặc đã được xử lý.");
        }

        String rawToken = jwtUtil.extractToken(token);
        if (redisTemplate.hasKey(redisKeyUtil.getPaymentOutKey(rawToken))) {
            throw new BusinessException("Token đã bị hủy hoặc sử dụng.");
        }

        long transactionId = Long.parseLong(txIdObj.toString());
        TransactionEntity transaction = transactionService.getFirstById(transactionId);

        if (transaction.getStatus() == TransactionStatus.COMPLETED.getValue()) {
            throw new BusinessException("Giao dịch này đã hoàn thành trước đó.");
        }

        UserEntity user = userRepository.getFirstByUsername(username);
        if (user.getAccountBalance() < transaction.getAmount()) {
            throw new BusinessException("Số dư không đủ để thực hiện giao dịch.");
        }
        user.setAccountBalance(user.getAccountBalance() - transaction.getAmount());
        transaction.setStatus(TransactionStatus.COMPLETED.getValue());
        userRepository.save(user);
        transactionService.saveTransaction(transaction);

        try {
            PayoutDto body = PayoutDto.builder()
                    .toBin(transaction.getBankBin())
                    .amount(transaction.getAmount().longValue())
                    .toAccountNumber(transaction.getToAccountNumber())
                    .build();

            createPayout(body, username);
        } catch (Exception e) {
            throw new BusinessException("Lỗi phía ngân hàng: " + e.getMessage());
        }

        jwtUtil.revokePayoutToken(token);
    }
    @Async
    public void startWithdrawCountdown(Long transactionId) {
        try {
            log.info("Run schedule for transaction with id {}", transactionId);
            Thread.sleep(2 * 60 * 1000); // 2h = 7200000 ms
            TransactionEntity tx = transactionRepository.findById(transactionId).orElse(null);
            if (tx == null) return;
            if (TransactionStatus.PENDING.getValue() == tx.getStatus()) {
                tx.setStatus(TransactionStatus.CANCELLED.getValue());
                transactionService.saveTransaction(tx);
                log.warn("⏰ Giao dịch {} tự động huỷ do quá thời gian không xác nhận", transactionId);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("Luồng đếm thời gian bị gián đoạn: {}", e.getMessage());
        } catch (Exception e) {
            log.error("Lỗi khi tự huỷ giao dịch: {}", e.getMessage());
        }
    }

    public void deleteTransaction(Long transactionId) {
        transactionRepository.deleteById(transactionId);
    }
}
