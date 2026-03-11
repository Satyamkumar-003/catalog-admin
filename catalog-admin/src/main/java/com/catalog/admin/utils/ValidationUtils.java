package com.catalog.admin.utils;

import com.catalog.admin.common.AppException;

public final class ValidationUtils {

    private ValidationUtils() {
    }

    public static void requireNonBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw AppException.badRequest(fieldName + " is required");
        }
    }

    public static void requireMinLength(String value, String fieldName, int minLength) {
        if (value == null || value.length() < minLength) {
            throw AppException.badRequest(fieldName + " must be at least " + minLength + " characters");
        }
    }

    public static void requireMaxLength(String value, String fieldName, int maxLength) {
        if (value != null && value.length() > maxLength) {
            throw AppException.badRequest(fieldName + " must not exceed " + maxLength + " characters");
        }
    }
}
