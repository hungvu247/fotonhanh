package com.fotonhanh.constant;

public enum VerificationLevel {
    NONE,               // chưa xác minh
    BASIC,              // xác minh email / số điện thoại
    ID_VERIFIED,        // đã xác minh giấy tờ tùy thân (CCCD)
    BUSINESS_VERIFIED, // xác minh doanh nghiệp / studio
}
