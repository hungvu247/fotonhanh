package com.fotonhanh.constant;

public enum PhotographerException {
    NOT_FOUND("Photographer not found"),
    DUPLICATE_USER("Photographer already exists for userId=%s"),
    DUPLICATE_LINK("Photographer with linkSocial=%s already exists"),
    DUPLICATE_STUDIO("Photographer already exists for this user in studio");

    private final String message;

    PhotographerException(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }
}
