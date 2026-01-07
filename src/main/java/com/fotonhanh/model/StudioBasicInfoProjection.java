package com.fotonhanh.model;

public interface StudioBasicInfoProjection {
    String getStudioName();
    Long getNumberOfBooking();
    Long getNumberOfReviews();
    String getImgCoverUrl();
    String getImgAvtUrl();
    String getPhoneNumber();
    String getEmail();
    String getLinkFacebook();
    String getLinkInstagram();
    String getLinkWebsite();
    String getLinkTiktok();
    Double getRating();
    Boolean getIsVerified(); // dùng Boolean để null-safe
}
