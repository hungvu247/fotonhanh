package com.fotonhanh.service;

import com.fotonhanh.model.BankBinDto;
import com.fotonhanh.model.payment.BankResponse;
import com.fotonhanh.model.payment.BankVietQrDto;
import com.fotonhanh.util.ApiClient;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class VietQRService {
    private final ApiClient apiClient;

    @Value("${vietQR.get-all-bank-url}")
    private  String GET_ALL_BANK_URL;

    @Cacheable(value = "banks", key = "'allBanks'")
    public List<BankBinDto> getAllBanks() {
        BankResponse data = apiClient.get(GET_ALL_BANK_URL, BankResponse.class, null);
        return data.getData().stream()
                .map(b -> BankBinDto.builder()
                        .id(b.getId())
                        .bin(b.getBin())
                        .logo(b.getLogo())
                        .bankCode(b.getCode())
                        .bankName(b.getName())
                        .build())
                .collect(Collectors.toList());
    }
}
