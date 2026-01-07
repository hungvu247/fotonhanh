package com.fotonhanh.service.serviceImpl;

import com.fotonhanh.constant.DiscountType;
import com.fotonhanh.constant.RoleType;
import com.fotonhanh.constant.VoucherStatus;
import com.fotonhanh.entity.RoleEntity;
import com.fotonhanh.entity.UserEntity;
import com.fotonhanh.entity.VoucherEntity;
import com.fotonhanh.mapper.VoucherMapper;
import com.fotonhanh.model.PageRequest;
import com.fotonhanh.model.common.BusinessException;
import com.fotonhanh.model.voucher.*;
import com.fotonhanh.repository.BookingRepository;
import com.fotonhanh.repository.RoleRepository;
import com.fotonhanh.repository.UserRepository;
import com.fotonhanh.repository.VoucherRepository;
import com.fotonhanh.service.VoucherService;
import com.fotonhanh.specification.VoucherSpecification;
import com.fotonhanh.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Service
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class VoucherServiceImpl implements VoucherService {

    private final VoucherRepository voucherRepository;
    private final VoucherMapper voucherMapper;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final BookingRepository bookingRepository;
    private final JwtUtil jwtUtil;

    @Override
    @Transactional
    public VoucherResponseDTO createVoucher(VoucherRequestDTO request, String token) {
        if (voucherRepository.existsByCode(request.getCode())) {
            throw new BusinessException("Mã voucher '" + request.getCode() + "' đã tồn tại.");
        }
        validateDates(new Date(), request.getEndDate());

        VoucherEntity entity = voucherMapper.toEntity(request);
        UserEntity user = userRepository.getFirstByUsername(jwtUtil.getUsernameFromToken(token));
        RoleEntity adminRole = roleRepository.getByName(RoleType.ROLE_ADMIN.name());
        if (user.getRoles().contains(adminRole))
            entity.setCreatedByAdmin(true);
        VoucherEntity savedEntity = voucherRepository.save(entity);

        return voucherMapper.toResponse(savedEntity);
    }

    @Override
    @Transactional
    public VoucherResponseDTO updateVoucher(Long id, VoucherRequestDTO request) {
        VoucherEntity existingVoucher = voucherRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Không tìm thấy voucher với ID: " + id));

        Date now = new Date();
        if (bookingRepository.existsByVouchers_VoucherId(id)){
            throw new BusinessException("Voucher đã được khách hàng sử dụng, không thể sửa");
        }

        // Check xem code mới có bị trùng với voucher khác không (trừ chính nó ra)
        if (voucherRepository.existsByCodeAndVoucherIdNot(request.getCode(), id)) {
            throw new BusinessException("Mã voucher '" + request.getCode() + "' đã được sử dụng bởi voucher khác.");
        }
        validateDates(now, request.getEndDate());

        // Update fields
        voucherMapper.updateEntity(existingVoucher, request);

        VoucherEntity updatedEntity = voucherRepository.save(existingVoucher);
        return voucherMapper.toResponse(updatedEntity);
    }

    @Override
    @Transactional
    public void deleteVoucher(Long id) {
        if (!voucherRepository.existsById(id)) {
            throw new BusinessException("Voucher không tồn tại.");
        }
        VoucherEntity existingVoucher = voucherRepository.getFirstByVoucherId(id);
        Date now = new Date();
        if (now.after(existingVoucher.getStartDate())
                && now.before(existingVoucher.getEndDate())
                && existingVoucher.getUsageLimit() > 0)
            throw new BusinessException("Voucher đang trong quá trình thực hiện, không thể sửa");

        existingVoucher.setStatus(VoucherStatus.DELETED.getValue());
        voucherRepository.save(existingVoucher);
    }

    @Override
    public VoucherResponseDTO getVoucherById(Long id) {
        VoucherEntity entity = voucherRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Voucher không tồn tại."));
        return voucherMapper.toResponse(entity);
    }

    @Override
    public Page<VoucherResponseDTO> getAllVouchers(VoucherFilterDTO filter, PageRequest page, String token) {
        String username = jwtUtil.getUsernameFromToken(token);
        Pageable pageable = org.springframework.data.domain.PageRequest.of(page.getPage(), page.getSize());
        Specification<VoucherEntity> spec = VoucherSpecification.getSpecification(filter, username);
        Page<VoucherEntity> pageResult = voucherRepository.findAll(spec, pageable);
        return pageResult.map(voucherMapper::toResponse);
    }

    @Override
    public VoucherResponseDTO getVoucherByCode(String code) {
        VoucherEntity entity = voucherRepository.findByCode(code)
                .orElseThrow(() -> new BusinessException("Mã voucher không hợp lệ."));
        return voucherMapper.toResponse(entity);
    }

    @Override
    public CheckVoucherResponseDTO calculateDiscount(CheckVoucherRequestDTO request) {
        BigDecimal discountAmount = calculateDiscount(request.getVoucherCode(), request.getMoney(), true);
        return CheckVoucherResponseDTO.builder()
                .discountAmount(discountAmount)
                .finalPrice(request.getMoney().subtract(discountAmount))
                .originalPrice(request.getMoney())
                .build();
    }


    @Override
    public List<VoucherResponseDTO> getVoucherForUsing(UsingVoucherDTO payload, String token) {
        Date now = new Date();
        List<VoucherEntity> data;

        // 1. Lấy danh sách voucher khả dụng theo tiêu chí Admin/Provider
        if (Boolean.TRUE.equals(payload.getIsCreatedByAdmin())) {
            data = voucherRepository.getByCreatedByAdminAndStartDateBefore(true, now);
        } else {
            data = voucherRepository.getByCreatedByAndStartDateBefore(payload.getProviderUsername(), now);
        }

        String username = jwtUtil.getUsernameFromToken(token);
        UserEntity user = userRepository.getFirstByUsername(username);
        List<Long> usedVoucherIds = bookingRepository.findUsedVoucherIdsByCustomer(user.getId());

        return data.stream()
                .filter(voucher -> !usedVoucherIds.contains(voucher.getVoucherId()))
                .filter(voucher -> voucher.getUsageCount() < voucher.getUsageLimit())
                .map(voucherMapper::toResponse)
                .toList();
    }

    public BigDecimal calculateDiscount(String code, BigDecimal totalOrderValue, Boolean requiredCheck) {
        VoucherEntity voucher = voucherRepository.findByCode(code)
                .orElseThrow(() -> new BusinessException("Mã voucher không tồn tại."));
        if (requiredCheck) {
            if (voucher.getStatus() != VoucherStatus.ACTIVE.getValue()) {
                throw new BusinessException("Voucher đã bị vô hiệu hóa hoặc không khả dụng.");
            }

            Date now = new Date();
            if (now.before(voucher.getStartDate())) {
                throw new BusinessException("Voucher chưa đến đợt áp dụng.");
            }
            if (now.after(voucher.getEndDate())) {
                throw new BusinessException("Voucher đã hết hạn.");
            }

            if (voucher.getUsageLimit() > 0 && voucher.getUsageCount() >= voucher.getUsageLimit()) {
                throw new BusinessException("Voucher đã hết lượt sử dụng.");
            }

            if (totalOrderValue.compareTo(voucher.getMinOrderValue()) < 0) {
                throw new BusinessException("Đơn hàng chưa đạt giá trị tối thiểu: " + voucher.getMinOrderValue());
            }
        }

        BigDecimal discountAmount = BigDecimal.ZERO;

        // --- Cập nhật: Dùng Enum DiscountType ---

        // TRƯỜNG HỢP 1: PHẦN TRĂM (%)
        if (voucher.getDiscountType() == DiscountType.PERCENTAGE.getValue()) {

            // Công thức: Total * (Value / 100)
            BigDecimal percent = voucher.getDiscountValue().divide(BigDecimal.valueOf(100));
            discountAmount = totalOrderValue.multiply(percent);

            // Check Max Discount Amount (Trần giảm giá)
            if (voucher.getMaxDiscountAmount() != null
                    && discountAmount.compareTo(voucher.getMaxDiscountAmount()) > 0) {
                discountAmount = voucher.getMaxDiscountAmount();
            }

            // TRƯỜNG HỢP 2: TIỀN MẶT (FIXED)
        } else if (voucher.getDiscountType() == DiscountType.FIXED_AMOUNT.getValue()) {

            discountAmount = voucher.getDiscountValue();

            // Không được giảm quá số tiền đơn hàng (tránh âm tiền)
            if (discountAmount.compareTo(totalOrderValue) > 0) {
                discountAmount = totalOrderValue;
            }
        }

        return discountAmount;
    }

    private void validateDates(Date start, Date end) {
        if (start != null && end != null && start.after(end)) {
            throw new BusinessException("Ngày bắt đầu được nằm trong quá khứ!");
        }
    }
}