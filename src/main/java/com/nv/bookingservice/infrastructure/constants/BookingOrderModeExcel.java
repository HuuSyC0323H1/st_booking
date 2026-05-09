package com.nv.bookingservice.infrastructure.constants;

import com.nv.bookingservice.infrastructure.exception.NVException;

public enum BookingOrderModeExcel {
    SELECTED,
    FILTER;

    public static BookingOrderModeExcel parseMode(String mode) {
        if (mode == null || mode.isBlank()) {
            throw new NVException("Mode không được để trống");
        }
        try {
            return BookingOrderModeExcel.valueOf(mode.toUpperCase().trim());
        } catch (IllegalArgumentException e) {
            throw new NVException("Mode không hợp lệ: " + mode + ". Chỉ chấp nhận SELECTED hoặc FILTER.");
        }
    }
}
