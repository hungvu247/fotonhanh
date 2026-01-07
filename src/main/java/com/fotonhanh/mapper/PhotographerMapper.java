package com.fotonhanh.mapper;

import com.fotonhanh.entity.BookingEntity;
import com.fotonhanh.entity.BusinessProfileEntity;
import com.fotonhanh.entity.BusinessProfileImageEntity;
import com.fotonhanh.entity.UserEntity;
import com.fotonhanh.model.PhotographerDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.util.Collection;

@Mapper(componentModel = "spring")
public interface PhotographerMapper {

    @Mapping(target = "userId", source = "id")
    @Mapping(target = "businessName", source = "businessProfile.name")
    @Mapping(target = "province", source = "businessProfile.province")
    @Mapping(target = "district", source = "businessProfile.district")
    @Mapping(target = "address", source = "businessProfile.address")
    @Mapping(target = "isVerified", source = "businessProfile.isVerified")
    @Mapping(source = "businessProfile.ratingAvg", target = "ratingAvg")
    @Mapping(source = "businessProfile.status", target = "status")
    @Mapping(source = "businessProfile.portfolioIntro", target = "portfolioIntro")
    @Mapping(source = "businessProfile.verificationLevel", target = "verificationLevel")
    @Mapping(target = "isShowInfo", ignore = true)

    // 1. Avatar
    @Mapping(target = "imageUrl", expression = "java(getPrimaryImage(entity.getBusinessProfile()))")

    // 2. Cover Image
    @Mapping(target = "coverImageUrl", expression = "java(getCoverImage(entity.getBusinessProfile()))")


    @Mapping(target = "reviewCount", expression = "java(entity.getBusinessProfile() != null ? countCompletedBookings(entity.getBusinessProfile().getBookings()) : 4)")
    PhotographerDTO toDto(UserEntity entity);

    // --- Logic 1: Lấy Avatar ---
    default String getPrimaryImage(BusinessProfileEntity profile) {
        String DEFAULT_IMAGE = "https://res.cloudinary.com/ds77lah1c/image/upload/v1760464417/studios/15/khkttqamhw1ftyev3hxj.jpg";

        if (profile == null || profile.getImages() == null || profile.getImages().isEmpty()) {
            return DEFAULT_IMAGE;
        }

        return profile.getImages().stream()
                .filter(img -> Boolean.TRUE.equals(img.getIsPrimary()) && "avatar".equals(img.getCaption()))
                .findFirst()
                .map(BusinessProfileImageEntity::getImageUrl)
                .orElseGet(() -> {
                    String firstImgUrl = profile.getImages().get(0).getImageUrl();
                    return (firstImgUrl != null && !firstImgUrl.isEmpty()) ? firstImgUrl : DEFAULT_IMAGE;
                });
    }

    // --- Logic 2: Lấy Cover Image ---
    default String getCoverImage(BusinessProfileEntity profile) {
        String DEFAULT_COVER = null;

        if (profile == null || profile.getImages() == null || profile.getImages().isEmpty()) {
            return DEFAULT_COVER;
        }

        return profile.getImages().stream()
                .filter(img -> "cover".equalsIgnoreCase(img.getCaption()))
                .findFirst()
                .map(BusinessProfileImageEntity::getImageUrl)
                .orElse(DEFAULT_COVER);
    }

    // --- Logic 3: Đếm Booking ---
    // Dùng Collection để nhận được cả Set (từ Entity) và List
    @Named("countCompletedBookings")
    default int countCompletedBookings(Collection<BookingEntity> bookings) {
        if (bookings == null || bookings.isEmpty()) {
            return 0;
        }
        return (int) bookings.stream()
                .filter(booking -> booking.getStatus() != null && booking.getStatus() == 3)
                .count();
    }
}