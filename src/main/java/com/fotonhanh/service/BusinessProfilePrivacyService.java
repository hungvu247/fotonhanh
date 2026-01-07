package com.fotonhanh.service;

public interface BusinessProfilePrivacyService {
    boolean canViewPrivateContact(Long viewerId, Long profileUserId, boolean isAdmin);
}
