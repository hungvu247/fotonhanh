package com.fotonhanh.service.serviceImpl;

import com.fotonhanh.entity.UserEntity;
import com.fotonhanh.model.common.BusinessException;
import com.fotonhanh.model.payment.CheatBalanceRequest;
import com.fotonhanh.repository.UserRepository;
import com.fotonhanh.service.MigrationService;
import com.fotonhanh.util.EncryptionUtil;
import com.fotonhanh.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class MigrationServiceImpl implements MigrationService {
    private final UserRepository userRepository;
    private static final Logger logger = LoggerFactory.getLogger(MigrationServiceImpl.class);

    @Override
    @Transactional
    public void EncryptData() {
        List<UserEntity> users = userRepository.findAll();
        int count = 0;
        for (UserEntity user : users) {
            // Lấy giá trị raw từ DB (lúc này DB đã là varchar nhưng chứa số dạng chuỗi "100.0")
            // Hoặc lấy qua entity (Entity sẽ parse string "100.0" thành double 100.0 nhờ logic try-catch cũ)
            Double balance = user.getAccountBalance();

            if (balance != null) {
                // Mã hóa thủ công
                String encrypted = EncryptionUtil.encrypt(String.valueOf(balance));

                // Update trực tiếp bằng Native Query để tránh Dirty Checking của Hibernate
                userRepository.updateBalanceNative(user.getId(), encrypted);
                count++;
            }
        }
        logger.info("Đã mã hóa xong {} bản ghi", count);
    }
    @Transactional
    public Double addMoney(CheatBalanceRequest request) {
        UserEntity user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new BusinessException("Không tìm thấy User ID: " + request.getUserId()));
        Double currentBalance = user.getAccountBalance();
        if (currentBalance == null) {
            currentBalance = 0.0;
        }

        Double newBalance = currentBalance + request.getAmount();
        user.setAccountBalance(newBalance);
        userRepository.save(user);

        return newBalance;
    }
}
