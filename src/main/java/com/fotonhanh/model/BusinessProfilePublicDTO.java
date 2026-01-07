package com.fotonhanh.model;

public record BusinessProfilePublicDTO(
        Long userId, String name, String province, String district, String street,
        Double ratingAvg, Boolean isVerified, java.util.List<String> imageUrls,
        java.util.List<ServicePackageBriefDTO> packages, boolean canViewPrivateContact
) {
    public BusinessProfilePublicDTO withCanViewPrivateContact(boolean can) {
        return new BusinessProfilePublicDTO(userId, name, province, district, street,
                ratingAvg, isVerified, imageUrls, packages, can);
    }
}
