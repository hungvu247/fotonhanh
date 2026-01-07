package com.fotonhanh.constant;

public enum PayoutEnum {
    PAYOUT_DESCRIPTION("Yêu cầu hoàn tiền"),
    PAYOUT_CATEGORY("PAYOUT_CATEGORY");

    private final String description;

    PayoutEnum(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
