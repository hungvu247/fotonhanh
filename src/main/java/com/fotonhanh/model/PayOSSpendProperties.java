package com.fotonhanh.model;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "payos.spend")
@Data
public class PayOSSpendProperties {
    private String baseUrl;
    private String clientId;
    private String apiKey;
    private String checkSumKey;
}
