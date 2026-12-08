package com.learneo.common.util;

import java.util.regex.Pattern;

import com.learneo.common.exception.BadRequestException;

public final class ValidationUtil {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private ValidationUtil() {
    }

    public static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    public static boolean isValidEmail(String email) {
        return !isBlank(email) && EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    public static void requireNonBlank(String value, String fieldName) {
        if (isBlank(value)) {
            throw new BadRequestException(fieldName + " must not be blank.");
        }
    }

    public static void requirePositive(Number value, String fieldName) {
        if (value == null || value.doubleValue() <= 0) {
            throw new BadRequestException(fieldName + " must be greater than zero.");
        }
    }
}
