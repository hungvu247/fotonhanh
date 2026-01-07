package com.fotonhanh.service;

import com.fotonhanh.model.payment.CheatBalanceRequest;

public interface MigrationService {
    void EncryptData();
    Double addMoney(CheatBalanceRequest request);
}
