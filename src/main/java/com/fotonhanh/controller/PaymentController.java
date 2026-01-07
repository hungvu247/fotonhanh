package com.fotonhanh.controller;

import com.fotonhanh.model.ResultInfo;
import com.fotonhanh.model.payment.*;
import com.fotonhanh.service.UserService;
import com.fotonhanh.service.VietQRService;
import com.fotonhanh.service.serviceImpl.PaymentServiceImpl;
import com.fotonhanh.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import vn.payos.model.v1.payouts.Payout;

@RestController
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
@RequestMapping("/api/payment")
public class PaymentController {
    private final PaymentServiceImpl paymentService;
    private final UserService userService;
    private final JwtUtil jwtUtil;
    private final VietQRService vietQRService;

    /**
     * Rut tien khoi he thong
     *
     * @param body
     * @param token
     * @return
     */
    @PostMapping("/create-payout")
    public ResultInfo<?> createPayout(@RequestBody PayoutDto body,
                                      @RequestHeader("Authorization") String token) {
        String username = jwtUtil.getUsernameFromToken(token);
        Payout payout = paymentService.createPayout(body, username);
        return ResultInfo.builder()
                .data(payout)
                .status(ResultInfo.RESULT_OK)
                .message("Ok")
                .build();
    }

    /**
     * Lay so du tai khoan
     *
     * @param token
     * @return
     */
    @GetMapping("/get-balance")
    public ResultInfo<?> getBalance(@RequestHeader("Authorization") String token) {
        String username = jwtUtil.getUsernameFromToken(token);
        return ResultInfo.builder()
                .data(userService.getBalance(username))
                .status(ResultInfo.RESULT_OK)
                .message("Ok")
                .build();
    }

    /**
     * Lay danh sach ngan hang
     *
     * @return
     */
    @GetMapping("/get-bank")
    public ResultInfo<?> getAllBankBin() {
        return ResultInfo.builder()
                .data(vietQRService.getAllBanks())
                .status(ResultInfo.RESULT_OK)
                .message("Ok")
                .build();
    }

    /**
     * Lay danh sach giao dich cho nguoi dung
     *
     * @param token
     * @return
     */
    @GetMapping("/get-all-transactions")
    public ResultInfo<?> getAllTransactions(@RequestHeader("Authorization") String token) {
        String username = jwtUtil.getUsernameFromToken(token);
        return ResultInfo.builder()
                .data(paymentService.getAllTransactions(username))
                .status(ResultInfo.RESULT_OK)
                .message("Ok")
                .build();
    }

    /**
     * Gui email yeu cau rut tien
     *
     * @param token
     * @param payload
     * @return
     */
    @PostMapping("/send-email")
    public ResultInfo<?> sendEmailConfirmGetMoney(@RequestHeader("Authorization") String token,
                                                  @RequestBody WithdrawRequestDto payload) {
        String username = jwtUtil.getUsernameFromToken(token);
        paymentService.sendEmailRequestWithdraw(username, payload);
        return ResultInfo.builder().build();
    }

    /**
     * Rut tien thanh cong
     *
     * @param payload
     * @return
     */
    @PostMapping("/confirm-withdraw")
    public ResultInfo<?> confirmWithdraw(@RequestBody ConfirmPayoutDto payload) {
        paymentService.confirmWithdraw(payload.getToken());
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .message("Xác nhận rút tiền thành công!")
                .build();
    }

    @PostMapping("/deposit-money")
    public ResultInfo<?> depositMoney(@RequestBody DepositMoneyDto payload, @RequestHeader("Authorization") String token) {
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .message("Nạp tiền thành công")
                .data(paymentService.depositMoney(payload, token))
                .build();
    }

    @PutMapping("/chane-status-deposit-money")
    public ResultInfo<?> changeStatusDepositMoney(@RequestBody ChangeStatusDepositMoneyDto payload, @RequestHeader("Authorization") String token) {
        paymentService.changeStatusDepositMoney(payload, token);
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .message("Nạp tiền thành công")
                .build();
    }

    @GetMapping("/delete-transaction/{transactionId}")
    public ResultInfo<?> deleteTransction(@PathVariable Long transactionId) {
        paymentService.deleteTransaction(transactionId);
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .message("Nạp tiền thành công")
                .build();
    }
}
