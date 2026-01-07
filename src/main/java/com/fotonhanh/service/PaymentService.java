package com.fotonhanh.service;

import com.fotonhanh.model.CheckoutResponseDto;
import com.fotonhanh.model.payment.ChangeStatusDepositMoneyDto;
import com.fotonhanh.model.payment.DepositMoneyDto;
import com.fotonhanh.model.payment.PayoutDto;
import com.fotonhanh.model.payment.WithdrawRequestDto;
import vn.payos.model.v1.payouts.Payout;
import vn.payos.model.v1.payouts.PayoutRequests;

public interface PaymentService {
     Payout createPayout(PayoutDto payload, String username);

    void sendEmailRequestWithdraw(String username, WithdrawRequestDto dto);

    CheckoutResponseDto depositMoney(DepositMoneyDto payload, String token);

    void changeStatusDepositMoney(ChangeStatusDepositMoneyDto payload, String token);
}
