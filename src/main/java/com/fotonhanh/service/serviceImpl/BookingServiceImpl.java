package com.fotonhanh.service.serviceImpl;

import com.fotonhanh.constant.*;
import com.fotonhanh.entity.*;
import com.fotonhanh.model.CheckoutResponseDto;
import com.fotonhanh.model.booking.*;
import com.fotonhanh.model.cart.ExtraServicePackageCartDTO;
import com.fotonhanh.model.common.BusinessException;
import com.fotonhanh.model.notification.CreateNotificationDto;
import com.fotonhanh.model.schedule.UpdateScheduleForBookingDto;
import com.fotonhanh.repository.*;
import com.fotonhanh.service.*;
import com.fotonhanh.util.CodeByTimeGenerator;
import com.fotonhanh.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.payos.PayOS;
import vn.payos.model.v2.paymentRequests.CreatePaymentLinkRequest;
import vn.payos.model.v2.paymentRequests.CreatePaymentLinkResponse;
import vn.payos.model.v2.paymentRequests.PaymentLinkItem;

import java.text.SimpleDateFormat;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;


@Service
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class BookingServiceImpl implements BookingService {

    private final BookingRepository bookingRepository;
    private final ServicePackageRepository servicePackageRepository;
    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;
    private final RoleRepository roleRepository;
    private final ProductBookingRepository productBookingRepository;
    private final TransactionService transactionService;
    private final NotificationService notificationService;
    private final VoucherRepository voucherRepository;
    private final ServiceCartRepository serviceCartRepository;
    private final VoucherService voucherService;
    private final CartRepository cartRepository;
    private final ServiceCartRepository svcCartRepository;
    private final EmailService emailService;
    @Qualifier("payOSReceive")
    private final PayOS payOS;
    private final ExtraServiceRepository extraServiceRepository;
    private final ChatService chatService;

    @Value("${booking.returnUrl}")
    private String RETURN_URL;
    @Value("${booking.cancelUrl}")
    private String CANCEL_URL;
    @Value("${booking.returnUrlMultiple}")
    private String RETURN_URL_MULTIPLE;
    @Value("${booking.cancelUrlMultiple}")
    private String CANCEL_URL_MULTIPLE;
    @Value("${booking.returnRemaingUrl}")
    private String RETURN_REMAIN_URL;

    @Value("${booking.page}")
    private String BOOKING_PAGE_URL;


    private final Logger logger = LoggerFactory.getLogger(BookingServiceImpl.class);

    @Override
    public CheckoutResponseDto createBookings(List<CreateBookingDto> bookingDto, String token) {
        List<BookingEntity> bookingEntities = new ArrayList<>();
        Long totalPrice = 0L;
        if (bookingDto.get(0).getPaymentType() == PaymentType.ONLINE_PAYMENT.getValue()) {
            for (CreateBookingDto dto : bookingDto) {
                totalPrice += dto.getPrice();
                bookingEntities.add(validateCreateBooking(dto, token, PaymentStatus.PENDING.getValue()));
            }
            if (totalPrice < 10000L) {
                throw new BusinessException(BookingEnum.LOWER_MIN_PRICE.getMessage());
            }
            for (BookingEntity bookingEntity : bookingEntities) {
                TransactionEntity tx = TransactionEntity.builder()
                        .booking(bookingEntity)
                        .amount(bookingEntity.getServicePackage().getDeposit().doubleValue())
                        .paymentMethod(PaymentType.ONLINE_PAYMENT.getValue())
                        .status(TransactionStatus.PENDING.getValue())
                        .typeOfTransaction(TypeOfTransaction.TRANSFER.getValue())
                        .build();
                transactionService.saveTransaction(tx);
            }
            PaymentLinkCustomDto paymentLinkCustomDto = getPaymentLinkItems(bookingEntities, 1, bookingDto);

            CreatePaymentLinkRequest req = CreatePaymentLinkRequest.builder()
                    .orderCode(CodeByTimeGenerator.generateOrderCode())
                    .description(BookingEnum.BOOKING_DESCRIPTION.getMessage() + " combo")
                    .amount(paymentLinkCustomDto.getPrice())
                    .item(paymentLinkCustomDto.getPaymentLinkItem())
                    .returnUrl(RETURN_URL_MULTIPLE + paymentLinkCustomDto.getBookingIdStrings())
                    .cancelUrl(CANCEL_URL_MULTIPLE + paymentLinkCustomDto.getBookingIdStrings())
                    .build();

            try {
                CreatePaymentLinkResponse res = payOS.paymentRequests().create(req);
                return CheckoutResponseDto.builder()
//                    .bookingCode(booking.getBookingId())
                        .checkoutUrl(res.getCheckoutUrl())
                        .build();
            } catch (Exception e) {
                throw new BusinessException("Lỗi tạo link thanh toán: " + e.getMessage());
            }
        } else {
            long total = bookingDto.stream()
                    .map(CreateBookingDto::getPrice)
                    .filter(Objects::nonNull)
                    .mapToLong(Long::longValue)
                    .sum();
            String username = jwtUtil.getUsernameFromToken(token);
            UserEntity user = userRepository.getFirstByUsername(username);
            if (user.getAccountBalance() < total) {
                throw new BusinessException("Số dư tài khoản không đủ");
            }
            user.setAccountBalance(user.getAccountBalance() - total);
            for (CreateBookingDto dto : bookingDto) {
                bookingEntities.add(validateCreateBooking(dto, token, PaymentStatus.DEPOSIT_COMPLETE.getValue()));

            }
            for (BookingEntity bookingEntity : bookingEntities) {
                TransactionEntity tx = TransactionEntity.builder()
                        .booking(bookingEntity)
                        .amount(bookingEntity.getServicePackage().getDeposit().doubleValue())
                        .paymentMethod(PaymentType.ADD_TO_ACCOUNT_BALANCE.getValue())
                        .status(TransactionStatus.PENDING.getValue())
                        .typeOfTransaction(TypeOfTransaction.TRANSFER.getValue())
                        .build();
                transactionService.saveTransaction(tx);
            }
            userRepository.save(user);
            return CheckoutResponseDto.builder()
                    .checkoutUrl(BOOKING_PAGE_URL)
                    .build();
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void changeStatusPaymentMultiple(List<Long> ids, int paymentStatus, int bookingStatus, int transactionStatus) {
        // Danh sách chứa các ID của ServiceCart cần xóa
        List<Long> serviceCartIdsToDelete = new ArrayList<>();

        for (Long bookingId : ids) {
            BookingEntity bookingEntity = bookingRepository.getFirstByBookingId(bookingId);

            try {
                Long serviceCartId = bookingEntity.getCartServiceId();

                if (serviceCartId != null) {
                    // Bước 1: Ngắt liên kết Booking -> ServiceCart
                    // (Bắt buộc phải làm trước khi xóa để tránh lỗi Deadlock/Foreign Key)
                    bookingEntity.setCartServiceId(null);

                    // Bước 2: Lưu và Flush ngay lập tức
                    // Để DB biết rằng Booking này không còn dính dáng gì đến ServiceCart kia nữa
                    bookingRepository.saveAndFlush(bookingEntity);

                    // Bước 3: Thêm ID ServiceCart vào danh sách chờ xóa
                    serviceCartIdsToDelete.add(serviceCartId);
                }
            } catch (Exception e) {
                throw new BusinessException("Lỗi khi tách ServiceCart khỏi Booking: " + bookingId);
            }


            Set<VoucherEntity> voucherEntityList = bookingEntity.getVouchers();
            for (VoucherEntity voucherEntity : voucherEntityList) {
                voucherEntity.setUsageCount(voucherEntity.getUsageCount() + 1);
                voucherEntity.setUsageLimit(voucherEntity.getUsageLimit() - 1);
                voucherRepository.save(voucherEntity);
            }

            UpdateBookingDto data = UpdateBookingDto.builder()
                    .bookingId(bookingId)
                    .build();
            changeStatusPayment(data, paymentStatus, bookingStatus, transactionStatus);
        }

        if (!serviceCartIdsToDelete.isEmpty()) {
            serviceCartRepository.deleteServiceCartsByIds(serviceCartIdsToDelete);
        }
    }

    @Override
    public BookingDto getById(Long id, String token) {
        String username = jwtUtil.getUsernameFromToken(token);
        BookingEntity bookingEntity = bookingRepository.getFirstByBookingId(id);
        BookingDto booking = bookingRepository.getBookingDtoById(id);

        if (booking == null)
            throw new BusinessException("Không tồn tại lịch đặt chụp");
        if (!booking.getCustomerName().equals(username) && !bookingEntity.getBusinessProfile().getUser().getUsername().equals(username))
            throw new BusinessException("Không có quyền xem lịch đặt chụp này");
        List<ExtraServicePackageCartDTO> extraServiceDtos =
                bookingEntity.getSelectedExtraServices()
                        .stream()
                        .map(es -> new ExtraServicePackageCartDTO(
                                es.getExtraServiceId(),
                                es.getName(),
                                es.getPrice()
                        ))
                        .toList();
        booking.setExtraServicePackages(extraServiceDtos);
        if (bookingEntity.getReview() != null) {
            ReviewBookingDetailDTO reviewBookingDetailDTO = ReviewBookingDetailDTO.builder()
                    .comment(bookingEntity.getReview().getComment())
                    .star(bookingEntity.getReview().getRating())
                    .build();
            booking.setReviewBookingDetail(reviewBookingDetailDTO);
        }
        Set<RoleEntity> roleEntities = bookingEntity.getBusinessProfile().getUser().getRoles();
        booking.setRolesFromEntities(roleEntities);
        return booking;
    }

    @Override
    public void confirmMarkShootDone(UpdateBookingDto payload) {
        BookingEntity booking = bookingRepository.getFirstByBookingId(payload.getBookingId());
        if (booking == null) throw new BusinessException(BookingEnum.NOT_FOUND.getMessage());
        booking.setStatus(BookingStatus.SHOOT_DONE.getValue());
        booking.setIsConfirmShootDone(true);
        UserEntity provider = booking.getBusinessProfile().getUser();
        provider.setAccountBalance(provider.getAccountBalance() + booking.getDeposit().doubleValue());
        emailService.sendNotificationAndEmailShootDoneConfirmed(booking.getBookingId(), BOOKING_PAGE_URL);
        userRepository.save(provider);
        bookingRepository.save(booking);
    }

    /**
     * Validate & find or create PENDING booking
     */
    BookingEntity validateCreateBooking(CreateBookingDto payload, String token, Integer paymentStatus) {
        Date now = new Date();
        if (payload.getStartScheduleDate().after(payload.getEndScheduleDate())) {
            throw new BusinessException(BookingEnum.START_AFTER_END.getMessage());
        }
        if (payload.getStartScheduleDate().before(now)) {
            throw new BusinessException(BookingEnum.DATE_IN_THE_PAST.getMessage());
        }

        String username = jwtUtil.getUsernameFromToken(token);
        UserEntity customer = userRepository.getFirstByUsername(username);
        if (customer == null) throw new BusinessException("Người dùng không tồn tại");

        ServicePackageEntity sp = servicePackageRepository.getFirstByPackageId(payload.getServicePackageId());
        if (sp == null) throw new BusinessException("Gói dịch vụ không tồn tại");


        BusinessProfileEntity provider = sp.getTypeServicePackage().getBusinessProfile();
        if (Objects.equals(customer.getId(), provider.getUserId()))
            throw new BusinessException("Không thể tự đăng kí dịch vụ của mình");

        List<BookingEntity> foundList = bookingRepository.findPendingBookingsToReuse(
                customer.getId(),
                sp.getPackageId(),
                paymentStatus,
                payload.getStartScheduleDate(),
                payload.getEndScheduleDate()
        );

        if (!foundList.isEmpty()) {
            return foundList.get(0);
        }
        boolean isOverlapping = bookingRepository.existsOverlappingScheduleV3(
                customer.getId(),
                payload.getServicePackageId(),
                payload.getStartScheduleDate(),
                payload.getEndScheduleDate(),
                payload.getPhoneNumber(),
                payload.getAddress(),
                -1L
        );

        if (isOverlapping) {
            throw new BusinessException("Dịch vụ đang trong quá trình thực hiện hoặc đã có lịch trùng.");
        }

        BookingEntity created = BookingEntity.builder()
                .servicePackage(sp)
                .customer(customer)
                .status(BookingStatus.PENDING.getValue())
                .paymentStatus(paymentStatus)
                .businessProfile(provider)
                .paymentType(payload.getPaymentType())
                .typeOfRequest(TypeOfRequest.CREATE_NEW.getValue())
                .startScheduleDate(payload.getStartScheduleDate())
                .endScheduleDate(payload.getEndScheduleDate())
                .address(payload.getAddress())
                .phoneNumber(payload.getPhoneNumber())
                .notes(payload.getNotes())
                .cartServiceId(payload.getServiceCartId())
                .deposit(payload.getPrice())
                .totalPrice(payload.getFullPackagePrice())
                .build();
        if (!payload.getVoucherIds().isEmpty()) {
            Set<VoucherEntity> vouchers = voucherRepository.getByVoucherIdIn(payload.getVoucherIds());
            created.setVouchers(vouchers);
        }
        if (payload.getPaymentType() == PaymentType.ONLINE_PAYMENT.getValue()) {
            created.setPaymentStatus(PaymentStatus.PENDING.getValue());
        } else {
            if ((payload.getPaymentType() == PaymentType.ADD_TO_ACCOUNT_BALANCE.getValue())) {
                created.setPaymentStatus(PaymentStatus.DEPOSIT_COMPLETE.getValue());
                ServiceCartEntity serviceCartEntity = serviceCartRepository.getFirstById(payload.getServiceCartId());
                serviceCartRepository.delete(serviceCartEntity);
            }
        }
        Set<ExtraServiceEntity> extraServiceEntities = extraServiceRepository.findByExtraServiceIdIn(payload.getExtraServiceIds());
        created.setSelectedExtraServices(extraServiceEntities);
        return bookingRepository.save(created);
    }

    // ========= STATUS CHANGE =========

    @Override
    @Transactional
    public void changeStatusBooking(UpdateBookingDto payload) {
        BookingEntity b = requireBooking(payload.getBookingId());
        b.setStatus(payload.getStatus());
        bookingRepository.save(b);
    }

    public void sendEmailBookingAccepted(BookingEntity booking) {
        UserEntity customer = booking.getCustomer();
        if (customer == null || customer.getEmail() == null) {
            logger.warn("⚠️ Không tìm thấy email khách hàng cho booking ID: {}", booking.getBookingId());
            return;
        }

        // Format ngày giờ đẹp
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        String startStr = booking.getStartScheduleDate() != null ?
                new SimpleDateFormat("dd/MM/yyyy HH:mm").format(booking.getStartScheduleDate()) : "N/A";
        String endStr = booking.getEndScheduleDate() != null ?
                new SimpleDateFormat("HH:mm").format(booking.getEndScheduleDate()) : "N/A";

        String content = String.format("""
                        <p>Xin chào <b>%s</b>,</p>
                        <p>Yêu cầu đặt lịch của bạn đã được <b>%s</b> xác nhận.</p>
                        <hr/>
                        <p><b>Mã đơn:</b> #%s</p>
                        <p><b>Dịch vụ:</b> %s</p>
                        <p><b>Thời gian:</b> %s - %s</p>
                        <p><b>Địa điểm:</b> %s</p>
                        <p><b>Tổng tiền:</b> %,.0f VND</p>
                        <p><b>Tiền cọc đã đóng:</b> %,.0f VND</p>
                        <hr/>
                        <p>Vui lòng đến đúng giờ để buổi chụp diễn ra thuận lợi nhất.</p>
                        """,
                customer.getFullName(),
                booking.getBusinessProfile().getName(), // Tên Studio/Thợ ảnh
                booking.getBookingId(),
                booking.getServicePackage().getName(),
                startStr, endStr,
                booking.getAddress(),
                (double) booking.getTotalPrice(),
                (double) booking.getDeposit()
        );

        // Link xem chi tiết đơn hàng (Cần config URL FE của bạn)
        // Ví dụ: https://fotonhanh.com/booking/view/123
        String viewUrl = "https://your-frontend-domain.com/booking/view/" + booking.getBookingId();

        Map<String, String> variables = new HashMap<>();
        variables.put("CONTENT", content);
        variables.put("BUTTON_TEXT", "Xem chi tiết đơn hàng"); // Nếu template có nút bấm
        variables.put("CONFIRM_URL", viewUrl);

        emailService.sendEmailWithTemplate(
                customer.getEmail(),
                "🎉 Đặt lịch thành công! - Đơn hàng #" + booking.getBookingId(),
                EmailEnum.TEMPALTE_WITHDRAW_MONEY.getMessage(),
                variables
        );

    }

    @Override
    @Transactional
    public void confirmBooking(UpdateBookingDto payload) {
        BookingEntity b = requireBooking(payload.getBookingId());

        // 1. Logic Confirm từ PENDING
        if (isStatus(b, BookingStatus.PENDING)) {
            handleConfirmPending(b); // Tách hàm con cho gọn
            return;
        }

        // 2. Logic Gỡ cờ hủy
        if (isStatus(b, BookingStatus.CONFIRMED) && isTypeReq(b, TypeOfRequest.CANCEL)) {
            b.setTypeOfRequest(null);
            bookingRepository.save(b);
            return;
        }

        throw new BusinessException("Không thể confirm booking ở trạng thái hiện tại");
    }

    // Hàm xử lý logic chính được tách ra
    private void handleConfirmPending(BookingEntity b) {
        b.setStatus(BookingStatus.CONFIRMED.getValue());
        b.setTypeOfRequest(null);
        UserEntity provider = b.getServicePackage().getTypeServicePackage().getBusinessProfile().getUser();
        List<BookingEntity> bookingNeedReject = bookingRepository.findOverlappingBookingsWithStatusZero(
                b.getBusinessProfile().getUserId(),
                b.getStartScheduleDate(),
                b.getEndScheduleDate()
        );
//        if(provider.isStudio())
        List<BookingEntity> allToSave = new ArrayList<>();
        if (provider.isStudio()) {
            List<BookingEntity> rejectedBookings = bookingNeedReject.stream()
                    .filter(booking -> !booking.getBookingId().equals(b.getBookingId()))
                    .peek(booking -> booking.setStatus(BookingStatus.REJECT.getValue()))
                    .peek(this::refundDepositToWallet)
                    .toList();
            allToSave.addAll(rejectedBookings);
            for (BookingEntity rejected : rejectedBookings) {
                emailService.sendNotificationAndEmail(rejected.getBookingId(), false, BOOKING_PAGE_URL);
            }
        }
        allToSave.add(b);
        bookingRepository.saveAll(allToSave);
        emailService.sendNotificationAndEmail(b.getBookingId(), true, BOOKING_PAGE_URL);

        try {
            chatService.createConversationForBooking(b.getBookingId());
        } catch (Exception e) {
            logger.error("Lỗi tạo cuộc trò chuyện cho Booking ID {}: {}", b.getBookingId(), e.getMessage());
        }
    }

    @Override
    @Transactional
    public void rejectBooking(UpdateBookingDto payload) {
        BookingEntity b = requireBooking(payload.getBookingId());

        // CASE 1: Studio chấp nhận yêu cầu hủy của khách (booking đã confirm, có typeOfRequest=CANCEL)
        if (isTypeReq(b, TypeOfRequest.CANCEL)) {
            ensureStatus(b, BookingStatus.CONFIRMED, "Chỉ xử lý hủy khi booking đang CONFIRMED");
            b.setStatus(BookingStatus.CANCELLED.getValue());
            b.setPaymentStatus(PaymentStatus.REFUND.getValue());
            b.setTypeOfRequest(null);

            refundDepositToWallet(b);
            bookingRepository.save(b);
            emailService.sendNotificationAndEmailCancellationAccepted(b.getBookingId(), BOOKING_PAGE_URL);
            return;
        }

        // CASE 2: Studio từ chối booking mới (khi đang PENDING)
        if (isStatus(b, BookingStatus.PENDING)) {
            b.setStatus(BookingStatus.REJECT.getValue());

            // nếu đã cọc (trường hợp hiếm khi cọc trước confirm), hoàn lại
            if (isPayment(b, PaymentStatus.DEPOSIT_COMPLETE)) {
                b.setPaymentStatus(PaymentStatus.REFUND.getValue());
                refundDepositToWallet(b);
            }
            emailService.sendEmailBookingRejected(b.getBookingId(), null, BOOKING_PAGE_URL);
            bookingRepository.save(b);
            return;
        }

        // CASE 3: Studio hủy do sự cố khi đã CONFIRMED (không có yêu cầu hủy từ khách) → tách hàm riêng nếu muốn
        if (isStatus(b, BookingStatus.CONFIRMED)) {
            b.setStatus(BookingStatus.CANCELLED.getValue());
            if (isPayment(b, PaymentStatus.DEPOSIT_COMPLETE)) {
                b.setPaymentStatus(PaymentStatus.REFUND.getValue());
                refundDepositToWallet(b);
            }
            emailService.sendNotificationAndEmailStudioCancelled(b.getBookingId(), BOOKING_PAGE_URL);
            bookingRepository.save(b);
            return;
        }

        throw new BusinessException("Không thể từ chối/hủy booking ở trạng thái hiện tại");
    }

    // ========= PAYMENT STATUS SYNC =========

    @Override
//    @Transactional
    public void changeStatusPayment(UpdateBookingDto payload, int paymentStatus, int bookingStatus, int transactionStatus) {
        BookingEntity b = requireBooking(payload.getBookingId());
        TransactionEntity tx = transactionService.getFirstByBookingId(b.getBookingId());
        if (tx == null) throw new BusinessException("Không tìm thấy transaction cho booking");

        //  PaymentStatus.COMPLETED.getValue(),
        //                BookingStatus.PENDING.getValue(),
        //                TransactionStatus.COMPLETED.getValue()
        if (bookingStatus == BookingStatus.CONFIRMED.getValue() &&
                transactionStatus == TransactionStatus.PENDING.getValue() &&
                paymentStatus == PaymentStatus.COMPLETED.getValue()) {
            String notificationMessage = "Thanh toán thành công, kiểm tra số dư tài khoản ngay nhé!";

            CreateNotificationDto notificationDto = CreateNotificationDto.builder()
                    .userId(b.getCustomer().getId())
                    .title("Thông báo đặt lịch")
                    .message(notificationMessage)
                    .type(NotificationEntity.NotificationType.BOOKING)
                    .referenceId(b.getBookingId())
                    .targetUrl("/booking/view")
                    .build();
            notificationService.createNotification(notificationDto);
        }

        b.setPaymentStatus(paymentStatus);
        b.setStatus(bookingStatus);
        tx.setStatus(transactionStatus);
        bookingRepository.saveAndFlush(b);
        transactionService.saveTransaction(tx);
    }

    // ========= CUSTOMER CANCEL FLOWS =========

    @Override
    @Transactional
    public void cancelRequest(Long bookingId, String token) {
        BookingEntity b = requireBooking(bookingId);
        String username = jwtUtil.getUsernameFromToken(token);
        UserEntity user = userRepository.getFirstByUsername(username);

        ensureStatus(b, BookingStatus.CONFIRMED,
                "Chỉ có thể gửi yêu cầu hủy khi booking đã được xác nhận");

        if (isTypeReq(b, TypeOfRequest.CANCEL)) {
            throw new BusinessException("Yêu cầu hủy đã tồn tại, vui lòng chờ bên chụp ảnh xử lý");
        }
        if (isTypeReq(b, TypeOfRequest.CANCEL_BY_PROVIDER)) {
            throw new BusinessException("Yêu cầu hủy đã tồn tại, vui lòng chờ khách hàng xử lý");
        }
        RoleEntity studioRole = roleRepository.getByName(RoleType.ROLE_STUDIO.name());
        RoleEntity photographerRole = roleRepository.getByName(RoleType.ROLE_PHOTOGRAPHER.name());
        if (user.getRoles().contains(studioRole) || user.getRoles().contains(photographerRole)) {
            b.setTypeOfRequest(TypeOfRequest.CANCEL_BY_PROVIDER.getValue());
        } else {
            b.setTypeOfRequest(TypeOfRequest.CANCEL.getValue());
        }
        bookingRepository.save(b);
        // notificationService.notifyStudio(...); // bật khi có
    }

    /**
     * Tính số tiền hoàn lại cho khách hàng khi hủy lịch chụp.
     * <p>
     * Quy định (áp dụng cho Bên B – Khách hàng):
     * - Bên A (studio) hủy: hoàn 100% tiền cọc.
     * - Bên B (khách hàng) hủy:
     * 1️⃣ Hủy trong 24h kể từ khi đặt lịch → hoàn 100% tiền cọc.
     * 2️⃣ Hủy sau 24h kể từ khi đặt lịch, còn ≥24h trước giờ chụp → hoàn 50% tiền cọc.
     * 3️⃣ Nếu còn <24h đến giờ chụp → hoàn 30% tiền cọc.
     */
    private double calculateRefundAmount(BookingEntity booking, Date cancelTime, boolean isCancelByCustomer) {
        Date start = booking.getStartScheduleDate();   // thời gian bắt đầu chụp
        Date created = booking.getCreatedAt();         // thời gian đặt lịch
        Double deposit = (double) booking.getServicePackage().getDeposit();       // tiền cọc

        if (start == null || created == null || cancelTime == null) {
            return 0.0;
        }

        // Nếu bên A (studio) hủy ⇒ luôn hoàn 100% deposit
        if (!isCancelByCustomer) {
            return -deposit;
        }

        long ONE_HOUR_MS = 60L * 60L * 1000L;
        long TWENTY_FOUR_HOURS = 24L * ONE_HOUR_MS;

        long elapsedSinceBooking = cancelTime.getTime() - created.getTime();
        long timeUntilStart = start.getTime() - cancelTime.getTime();

        double refundPercent;

        // 1️⃣ Hủy trong vòng 24h kể từ khi đặt → hoàn 100% deposit
        if (elapsedSinceBooking <= TWENTY_FOUR_HOURS) {
            refundPercent = 100.0;
        }
        // 2️⃣ Hủy sau 24h kể từ khi đặt, nhưng còn ≥24h trước giờ chụp → hoàn 50%
        else if (timeUntilStart >= TWENTY_FOUR_HOURS) {
            refundPercent = 50.0;
        }
        // 3️⃣ Còn <24h đến giờ chụp → hoàn 30%
        else {
            refundPercent = 30.0;
        }

        // Tính số tiền hoàn thực tế
        return deposit * refundPercent / 100.0;
    }


    @Override
    @Transactional
    public void cancelPendingBooking(Long bookingId) {
        BookingEntity b = requireBooking(bookingId);

        ensureStatus(b, BookingStatus.PENDING,
                "Chỉ có thể hủy khi booking đang chờ xác nhận");

        b.setStatus(BookingStatus.CANCELLED.getValue());

        if (isPayment(b, PaymentStatus.DEPOSIT_COMPLETE)) {
            b.setPaymentStatus(PaymentStatus.REFUND.getValue());
            refundDepositToWallet(b);
        } else {
            b.setPaymentStatus(PaymentStatus.FAILED.getValue()); // hoặc giữ PENDING tùy báo cáo
        }

        bookingRepository.save(b);
    }

    @Override
    @Transactional
    public void completeByCustomer(Long bookingId) {
        BookingEntity b = requireBooking(bookingId);
        ensureStatus(b, BookingStatus.CONFIRMED, "Chỉ hoàn tất khi booking đã được xác nhận");
        b.setStatus(BookingStatus.COMPLETED.getValue());
        bookingRepository.save(b);
    }

    @Override
    @Transactional
    public void waitPaymentFull(ShootDoneRequest payload) {
        BookingEntity booking = requireBooking(payload.getBookingId());
        Integer newVersion = productBookingRepository.findMaxVersionByBookingId(payload.getBookingId()) + 1;
        for (String url : payload.getUrls()) {
            if (url == null || url.isBlank()) continue;
            ProductBookingEntity p = ProductBookingEntity.builder()
                    .booking(booking)
                    .url(url)
                    .version(newVersion)
                    .build();
            booking.getProductBooking().add(p);
        }
        emailService.sendNotificationAndEmailPhotosDelivered(booking.getBookingId(), BOOKING_PAGE_URL, newVersion);
        // ✅ Đổi trạng thái sang COMPLETED
        booking.setStatus(BookingStatus.COMPLETED.getValue());
        if (newVersion == 1) {
            {
                UserEntity user = booking.getServicePackage().getTypeServicePackage().getBusinessProfile().getUser();
                user.setAccountBalance(user.getAccountBalance() + booking.getTotalPrice() - booking.getDeposit());
                userRepository.save(user);
            }
        }
        bookingRepository.save(booking);
    }


    @Override
    public CheckoutResponseDto paymentRemain(RemainBookingDto payload, String token) {
        BookingEntity booking = bookingRepository.getFirstByBookingId(payload.getBookingId());
        if (booking == null) throw new BusinessException(BookingEnum.NOT_FOUND.getMessage());
        TransactionEntity tx = TransactionEntity.builder()
                .booking(booking)
                .amount(payload.getPrice().doubleValue())
                .paymentMethod(payload.getPaymentType())
                .status(TransactionStatus.PENDING.getValue())
                .typeOfTransaction(TypeOfTransaction.TRANSFER.getValue())
                .build();
        transactionService.saveTransaction(tx);
//        long extraServicesPrice = booking.getSelectedExtraServices().stream()
//                .mapToLong(ExtraServiceEntity::getPrice) // Lấy giá của từng dịch vụ
//                .sum();

        if (payload.getPaymentType() == PaymentType.ONLINE_PAYMENT.getValue()) {
            if (payload.getPrice() < 10000L) {
                throw new BusinessException(BookingEnum.LOWER_MIN_PRICE.getMessage());
            }
            PaymentLinkItem item = getPaymentLinkItem(booking, 1, payload.getPrice());

            CreatePaymentLinkRequest req = CreatePaymentLinkRequest.builder()
                    .orderCode(CodeByTimeGenerator.generateOrderCode())
                    .description(BookingEnum.BOOKING_DESCRIPTION.getMessage() + " " + booking.getBookingId())
                    .amount(payload.getPrice())
                    .item(item)
                    .returnUrl(RETURN_REMAIN_URL + booking.getBookingId())
                    .cancelUrl(CANCEL_URL + booking.getBookingId())
                    .build();

            try {
                CreatePaymentLinkResponse res = payOS.paymentRequests().create(req);
                return CheckoutResponseDto.builder()
                        .bookingCode(booking.getBookingId())
                        .checkoutUrl(res.getCheckoutUrl())
                        .build();
            } catch (Exception e) {
                throw new BusinessException("Lỗi tạo link thanh toán: " + e.getMessage());
            }
        } else if (payload.getPaymentType() == PaymentType.DIRECT_PAYMENT.getValue()) {
            emailService.sendNotificationAndEmailPaymentPending(booking.getBookingId(), BOOKING_PAGE_URL, BOOKING_PAGE_URL);
            booking.setIsPaidOffline(true);
        } else {
            String usename = jwtUtil.getUsernameFromToken(token);
            UserEntity user = userRepository.getFirstByUsername(usename);
            if (user.getAccountBalance() < payload.getPrice().doubleValue()) {
                throw new BusinessException("Số dư tài khoản không đủ");
            }
            user.setAccountBalance(user.getAccountBalance() - payload.getPrice().doubleValue());
            userRepository.save(user);
            booking.setStatus(BookingStatus.WAIT_PAY_FULL.getValue());
            String notificationMessage = "Bạn đã thanh toán hoàn thiện gói chụp ảnh. Kiểm tra trạng thái lịch chụp ngày nào";

            CreateNotificationDto notificationDto = CreateNotificationDto.builder()
                    .userId(booking.getCustomer().getId())
                    .title("Nhắc nhở lịch hẹn")
                    .message(notificationMessage)
                    .type(NotificationEntity.NotificationType.BOOKING)
                    .referenceId(booking.getBookingId())
                    .targetUrl("/booking/view")
                    .build();
            notificationService.createNotification(notificationDto);
        }
        bookingRepository.save(booking);
        return CheckoutResponseDto.builder()
                .bookingCode(booking.getBookingId())
                .checkoutUrl("/booking/view")
                .build();
    }

    @Override
    @Transactional
    public void finishBooking(UpdateBookingDto payload) {
        BookingEntity booking = requireBooking(payload.getBookingId());
        TransactionEntity tx = transactionService.getFirstByBookingId(booking.getBookingId());
        if (tx == null) throw new BusinessException("Không tìm thấy transaction cho booking");

        // ✅ Chỉ cập nhật sang WAIT_PAY_FULL chứ KHÔNG hoàn tất luôn
        booking.setStatus(BookingStatus.WAIT_PAY_FULL.getValue());
        booking.setPaymentStatus(PaymentStatus.COMPLETED.getValue());
        tx.setStatus(TransactionStatus.COMPLETED.getValue());

        bookingRepository.saveAndFlush(booking);
        transactionService.saveTransaction(tx);
    }


    @Override
    public void markShootDone(UpdateBookingDto payload) {
        payload.setStatus(BookingStatus.SHOOT_DONE.getValue());
        BookingEntity booking = bookingRepository.getFirstByBookingId(payload.getBookingId());
        if (booking == null) throw new BusinessException(BookingEnum.NOT_FOUND.getMessage());
//        booking.setStatus(BookingStatus.SHOOT_DONE.getValue());
        booking.setIsConfirmShootDone(false);
        booking.setShootDoneDate(new Date());
        emailService.sendNotificationAndEmailShootDone(booking.getBookingId(), BOOKING_PAGE_URL, BOOKING_PAGE_URL);
        bookingRepository.save(booking);
    }

    @Override
    public void confirmPaidOffline(Long id) {
        BookingEntity data = bookingRepository.getFirstByBookingId(id);
        if (data == null) throw new BusinessException(BookingEnum.NOT_FOUND.getMessage());
        data.setStatus(BookingStatus.WAIT_PAY_FULL.getValue());
        emailService.sendNotificationAndEmailPaymentConfirmed(data.getBookingId(), BOOKING_PAGE_URL, BOOKING_PAGE_URL);
        bookingRepository.save(data);
    }

    @Override
    public void cancelCancelRequest(Long id) {
        BookingEntity data = bookingRepository.getFirstByBookingId(id);
        if (data == null) throw new BusinessException(BookingEnum.NOT_FOUND.getMessage());
        data.setTypeOfRequest(TypeOfRequest.CREATE_NEW.getValue());
        bookingRepository.save(data);
    }

    @Override
    public void approveCancelRequest(Long id) {
        BookingEntity data = bookingRepository.getFirstByBookingId(id);
        if (data == null) throw new BusinessException(BookingEnum.NOT_FOUND.getMessage());
        data.setStatus(BookingStatus.CANCELLED.getValue());
        double refundForCustomer;
        UserEntity customer = data.getCustomer();
        UserEntity provider = data.getServicePackage().getTypeServicePackage().getBusinessProfile().getUser();
        TransactionEntity transactionForProvider;
        TransactionEntity transactionForCustomer;
        List<TransactionEntity> transactionEntities = new ArrayList<>();

        if (data.getTypeOfRequest() == TypeOfRequest.CANCEL.getValue()) {
            refundForCustomer = calculateRefundAmount(data, new Date(), true);
            double moneyForProvider = data.getServicePackage().getDeposit() - refundForCustomer;
            provider.setAccountBalance(provider.getAccountBalance() + moneyForProvider);
            transactionForProvider = TransactionEntity.builder()
                    .booking(data)
                    .amount(moneyForProvider)
                    .paymentMethod(PaymentType.ADD_TO_ACCOUNT_BALANCE.getValue())
                    .status(TransactionStatus.COMPLETED.getValue())
                    .typeOfTransaction(TypeOfTransaction.REFUND.getValue())
                    .build();
            transactionEntities.add(transactionForProvider);

        } else {
            refundForCustomer = calculateRefundAmount(data, new Date(), false);
        }
        transactionForCustomer = TransactionEntity.builder()
                .booking(data)
                .amount(-refundForCustomer)
                .paymentMethod(PaymentType.ADD_TO_ACCOUNT_BALANCE.getValue())
                .status(TransactionStatus.COMPLETED.getValue())
                .typeOfTransaction(TypeOfTransaction.REFUND.getValue())
                .build();
        customer.setAccountBalance(customer.getAccountBalance() - refundForCustomer);
        List<UserEntity> userEntities = new ArrayList<>();
        userEntities.add(customer);
        userEntities.add(provider);
        transactionEntities.add(transactionForCustomer);
        transactionService.saveAll(transactionEntities);
        userRepository.saveAll(userEntities);
        bookingRepository.save(data);
    }

    @Override
    public void updateBookingSchedule(UpdateScheduleForBookingDto payload, String token) {
        String username = jwtUtil.getUsernameFromToken(token);
        UserEntity customer = userRepository.getFirstByUsername(username);
        BookingEntity booking = bookingRepository.getFirstByBookingId(payload.getBookingId());
        boolean isOverlapping = bookingRepository.existsOverlappingSchedule(
                customer.getId(),
                payload.getStartTime(),
                payload.getEndTime(),
                payload.getServicePackageId(),
                booking.getBookingId()
        );
        if (isOverlapping) {
            throw new BusinessException("Dịch vụ đang trong quá trình thực hiện hoặc đã có lịch trùng.");
        }
        booking.setStartScheduleDate(payload.getStartTime());
        booking.setEndScheduleDate(payload.getEndTime());
        bookingRepository.save(booking);
    }


    // ========= SEARCH =========

    @Override
    public Page<BookingDto> getAll(SearchBookingDto payload, int page, int size, String token) {
        String username = jwtUtil.getUsernameFromToken(token);
        UserEntity current = userRepository.getFirstByUsername(username);
        Pageable pageable = PageRequest.of(page, size);
        Page<BookingDto> pageResult;

        if (payload.getIsForCustomer()) {
            logger.info("🔹 Fetch bookings for CUSTOMER: {}", current.getUsername());
            pageResult = bookingRepository.searchBookings(
                    payload.getKeywords(),
                    payload.getStatus(),
                    current.getId(),
                    payload.getProvideServiceId(),
                    payload.getStartDate(),
                    payload.getEndDate(),
                    pageable
            );
        } else {
            logger.info("🔹 Fetch bookings for PROVIDER: {}", current.getUsername());
            pageResult = bookingRepository.searchBookings(
                    payload.getKeywords(),
                    payload.getStatus(),
                    payload.getCustomerId(),
                    current.getId(),
                    payload.getStartDate(),
                    payload.getEndDate(),
                    pageable
            );
        }
        List<Long> bookingIds = pageResult.getContent().stream()
                .map(BookingDto::getId)
                .filter(Objects::nonNull)
                .toList();

        if (!bookingIds.isEmpty()) {
            List<ProductBookingEntity> productBookings = productBookingRepository.findByBookingIds(bookingIds);
            Map<Long, Map<Integer, List<String>>> versionedLinksMap = productBookings.stream()
                    .collect(Collectors.groupingBy(
                            // 1. Key cấp 1: Booking ID (Long)
                            pb -> pb.getBooking().getBookingId(),

                            // SỬA Ở ĐÂY: Thêm <Long> để báo cho Java biết đang so sánh số Long
                            () -> new TreeMap<>(Comparator.<Long>reverseOrder()),

                            Collectors.groupingBy(
                                    // 2. Key cấp 2: Version (Integer)
                                    pb -> pb.getVersion() != null ? pb.getVersion() : 1,

                                    // SỬA Ở ĐÂY: Thêm <Integer> để báo cho Java biết đang so sánh số Integer
                                    () -> new TreeMap<>(Comparator.<Integer>reverseOrder()),

                                    Collectors.mapping(ProductBookingEntity::getUrl, Collectors.toList())
                            )
                    ));
            Map<Long, Set<RoleEntity>> rolesMap = bookingRepository.findAllById(bookingIds).stream()
                    .collect(Collectors.toMap(
                            BookingEntity::getBookingId,
                            be -> be.getBusinessProfile().getUser().getRoles()
                    ));
            Map<Long, List<ExtraServicePackageCartDTO>> extraServicesMap = bookingRepository.findAllById(bookingIds).stream()
                    .collect(Collectors.toMap(
                            BookingEntity::getBookingId,
                            be -> {
                                if (be.getSelectedExtraServices() == null) return new ArrayList<>();
                                return be.getSelectedExtraServices().stream()
                                        .map(es -> new ExtraServicePackageCartDTO(
                                                es.getExtraServiceId(),
                                                es.getName(),
                                                es.getPrice()
                                        ))
                                        .collect(Collectors.toList());
                            }
                    ));
            pageResult.getContent().forEach(dto -> {
                dto.setLinks(versionedLinksMap.getOrDefault(dto.getId(), new HashMap<>()));
                Set<RoleEntity> roleEntities = rolesMap.get(dto.getId());
                dto.setRolesFromEntities(roleEntities);
                dto.setExtraServicePackages(extraServicesMap.get(dto.getId()));
            });
        }

        return pageResult;
    }


    // ========= SHARED HELPERS =========

    private BookingEntity requireBooking(Long id) {
        BookingEntity b = bookingRepository.getFirstByBookingId(id);
        if (b == null) throw new BusinessException(BookingEnum.NOT_FOUND.getMessage());
        return b;
    }

    private void ensureStatus(BookingEntity b, BookingStatus expected, String msgIfNot) {
        if (!Objects.equals(b.getStatus(), expected.getValue())) {
            throw new BusinessException(msgIfNot);
        }
    }

    private boolean isStatus(BookingEntity b, BookingStatus st) {
        return Objects.equals(b.getStatus(), st.getValue());
    }

    private boolean isTypeReq(BookingEntity b, TypeOfRequest t) {
        return Objects.equals(b.getTypeOfRequest(), t.getValue());
    }

    private boolean isPayment(BookingEntity b, PaymentStatus ps) {
        return Objects.equals(b.getPaymentStatus(), ps.getValue());
    }

    /**
     * Hoàn cọc cho user, tiền sẽ trả về cho tài khoản của user he thong
     *
     * @param b la boking can hoan tien
     */
    private void refundDepositToWallet(BookingEntity b) {
        UserEntity user = b.getCustomer();
//        Double deposit = b.getServicePackage() != null ? b.getServicePackage().getDeposit() : 0d;
        Double deposit = b.getDeposit() != null ? b.getDeposit() : 0.0;
        if (deposit != null && deposit > 0) {
            user.setAccountBalance((user.getAccountBalance() == null ? 0d : user.getAccountBalance()) + deposit);
            TransactionEntity tx = TransactionEntity.builder()
                    .booking(b)
                    .amount(deposit)
                    .paymentMethod(PaymentType.ONLINE_PAYMENT.getValue())
                    .status(TransactionStatus.PENDING.getValue())
                    .typeOfTransaction(TypeOfTransaction.TRANSFER.getValue())
                    .build();
            transactionService.saveTransaction(tx);
            userRepository.save(user);
        }
        // Nếu dùng PayOS refund: gọi refund ở đây và log kết quả.
    }

    public boolean canViewPrivateContact(Long viewerId, Long profileUserId, Set<Integer> okStatuses, boolean isAdmin) {
        if (viewerId == null) return false;
        if (Objects.equals(viewerId, profileUserId)) return true;
        if (isAdmin) return true;
        return bookingRepository.existsByCustomer_IdAndBusinessProfile_UserIdAndStatusIn(
                viewerId, profileUserId, okStatuses
        );
    }

    private PaymentLinkItem getPaymentLinkItem(BookingEntity b, int quantity, long price) {
        return PaymentLinkItem.builder()
                .name(b.getServicePackage().getName())
                .quantity(quantity)
                .price(price)
                .build();
    }

    private PaymentLinkCustomDto getPaymentLinkItems(List<BookingEntity> bookingEntities, int quantity, List<CreateBookingDto> bookingDto) {
//        StringBuilder name = new StringBuilder("Thanh toan combo");
        Long price = 0L;
        List<Long> bookingIds = new ArrayList<>();
        StringBuilder bookingIdStrings = new StringBuilder();
        for (int i = 0; i < bookingEntities.size(); i++) {
            BookingEntity bookingEntity = bookingEntities.get(i);
            bookingIds.add(bookingEntity.getBookingId());
            bookingIdStrings.append(bookingEntity.getBookingId());
            if (i < bookingEntities.size() - 1) {
                bookingIdStrings.append(",");
            }
        }
        for (CreateBookingDto dto : bookingDto) {
            price += dto.getPrice();
        }
        System.out.println("check price " + price);
        String name = "Thanh toan hoa don combo";
        System.out.println(bookingIdStrings.toString());
        PaymentLinkItem paymentLinkItem = PaymentLinkItem.builder()
                .name(name)
                .quantity(quantity)
                .price(price)
                .build();
        return PaymentLinkCustomDto.builder()
                .paymentLinkItem(paymentLinkItem)
                .bookingIds(bookingIds)
                .bookingIdStrings(bookingIdStrings.toString())
                .price(price)
                .build();
    }

}
