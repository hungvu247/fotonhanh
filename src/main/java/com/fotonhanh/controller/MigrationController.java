package com.fotonhanh.controller;

import com.fotonhanh.annotation.Permission;
import com.fotonhanh.constant.RoleType;
import com.fotonhanh.model.ResultInfo;
import com.fotonhanh.model.payment.CheatBalanceRequest;
import com.fotonhanh.service.MigrationService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
@RequestMapping("/api/migration")
public class MigrationController {
    private final MigrationService migrationService;

    @PostMapping("/encrypt-balances")
    @Permission(roles = {RoleType.ROLE_ADMIN}, message = "Chỉ admin mới được call api này")
    public ResultInfo<?> encryptAllBalances() {
        migrationService.EncryptData();
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .message("Ok")
                .build();
    }

    @PostMapping("/add-balance")
    public ResultInfo<?> cheatBalances(@RequestBody CheatBalanceRequest request) {
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .data(migrationService.addMoney(request))
                .message("Ok")
                .build();
    }
}