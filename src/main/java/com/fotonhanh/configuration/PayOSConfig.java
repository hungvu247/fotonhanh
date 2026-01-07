package com.fotonhanh.configuration;

import com.fotonhanh.model.PayOSProperties;
import com.fotonhanh.model.PayOSSpendProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import vn.payos.PayOS;

@Configuration
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class PayOSConfig {

    private final PayOSProperties payOSProperties;
    private final PayOSSpendProperties payOSSpendProperties;


     //Bean dùng cho nhận tiền
    @Bean(name = "payOSReceive")
    @Primary
    public PayOS payOSReceive() {
        return new PayOS(
                payOSProperties.getClientId(),
                payOSProperties.getApiKey(),
                payOSProperties.getCheckSumKey()
        );
    }

    // Bean dùng cho chi tiền (payout)
    @Bean(name = "payOSSpend")
    public PayOS payOSSpend() {
        return new PayOS(
                payOSSpendProperties.getClientId(),
                payOSSpendProperties.getApiKey(),
                payOSSpendProperties.getCheckSumKey()
        );
    }

}
