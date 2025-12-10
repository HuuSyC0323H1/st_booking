package com.nv.bookingservice.infrastructure.vntrip.constants;

/**
 * @author Tieppv
 * @date 4/24/2025 - 10:09 AM
 * Description:
 */
public enum BookingType {
    HOTEL("hotel"),
    FLIGHT("flight"),
    COMBO("combo"),
    QUICKSTAY("quickstay");
    private String code;

    BookingType(String code) {
        this.code = code;
    }
}
