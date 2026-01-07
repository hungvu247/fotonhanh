package com.fotonhanh.service.serviceImpl;

import com.fotonhanh.entity.TransactionEntity;
import com.fotonhanh.model.admin.TransactionFilterRequest;
import com.fotonhanh.model.admin.TransactionForAdminDto;
import com.fotonhanh.repository.TransactionRepository;
import com.fotonhanh.service.TransactionService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TransactionServiceImpl implements TransactionService {

    private final TransactionRepository transactionRepository;

    @Override
    public Page<TransactionForAdminDto> getAllForAdmin(TransactionFilterRequest filter, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);

        var pageResult = transactionRepository.searchTransactions(
                filter != null ? filter.getTypeOfTransaction() : null,
                filter != null ? filter.getStatus() : null,
                filter != null && filter.getKeyword() != null && !filter.getKeyword().isBlank()
                        ? filter.getKeyword().trim()
                        : null,
                pageable
        );

        return pageResult.map(this::toDto);
    }

    @Override
    @Transactional
    public void saveTransaction(TransactionEntity data) {
        transactionRepository.save(data);
    }

    @Override
    public TransactionEntity getFirstByBookingId(long bookingId) {
        return transactionRepository.getFirstByBooking_BookingId(bookingId);
    }

    @Override
    public List<TransactionEntity> getAllForCustomer(String username) {
        return transactionRepository.findAllByCreatedByOrderByCreatedAtDesc(username);
    }

    @Override
    public TransactionEntity getFirstById(long id) {
        return transactionRepository.getFirstByTransactionId(id);
    }

    @Override
    public void saveAll(List<TransactionEntity> transactionEntities) {
        transactionRepository.saveAll(transactionEntities);
    }

    private TransactionForAdminDto toDto(TransactionEntity t) {
        return TransactionForAdminDto.builder()
                .transactionId(t.getTransactionId())
                .amount(t.getAmount())
                .status(t.getStatus())
                .typeOfTransaction(t.getTypeOfTransaction())
                .paymentMethod(t.getPaymentMethod())
                .createdAt(t.getCreatedAt())
                .customerName(t.getBooking() != null && t.getBooking().getCustomer() != null
                        ? t.getBooking().getCustomer().getFullName()
                        : null)
                .businessProfileName(t.getBooking() != null && t.getBooking().getBusinessProfile() != null
                        ? t.getBooking().getBusinessProfile().getName()
                        : null)
                .bookingId(t.getBooking() != null ? t.getBooking().getBookingId() : null)
                .build();
    }
}