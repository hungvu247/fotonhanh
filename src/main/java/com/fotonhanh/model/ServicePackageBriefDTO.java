package com.fotonhanh.model;

public record ServicePackageBriefDTO(
        Long packageId, String name, Double price, Integer duration, Integer numberOfPhotos
) {}
