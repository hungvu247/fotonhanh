package com.fotonhanh.model;

public record BusinessProfileCardDTO(
        Long userId, String name, String district, String province, String street,
        Double ratingAvg, Boolean isVerified
) {}

