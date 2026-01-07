package com.fotonhanh.service;

import com.fotonhanh.entity.TransactionEntity;
import com.fotonhanh.model.admin.TransactionFilterRequest;
import com.fotonhanh.model.admin.TransactionForAdminDto;
import org.springframework.data.domain.Page;

import java.util.List;

public interface TransactionService {
    Page<TransactionForAdminDto> getAllForAdmin(TransactionFilterRequest filter, int page, int size);

    void saveTransaction(TransactionEntity data);
    TransactionEntity getFirstByBookingId(long bookingId);
    List<TransactionEntity> getAllForCustomer(String username);
    TransactionEntity getFirstById(long id);

    void saveAll(List<TransactionEntity> transactionEntities);
}
