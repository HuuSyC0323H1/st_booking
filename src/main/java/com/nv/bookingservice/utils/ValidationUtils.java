package com.nv.bookingservice.utils;

import jakarta.validation.ConstraintValidatorContext;

import java.util.List;

public class ValidationUtils {

    public static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

    public static boolean isEmpty(List<?> l) {
        return l == null || l.isEmpty();
    }

    public static void addError(ConstraintValidatorContext c, String field, String msg) {
        c.buildConstraintViolationWithTemplate(msg)
                .addPropertyNode(field)
                .addConstraintViolation();
    }
}
