package com.nv.bookingservice.infrastructure.vntrip.constants;

import lombok.Getter;

/**
 * @author Tieppv
 * @date 4/24/2025 - 10:09 AM
 * Description:
 */
@Getter
public enum BookingType {
    HOTEL("hotel"),
    FLIGHT("flight"),
    COMBO("combo"),
    QUICKSTAY("quickstay"),
    TICKET("TICKET"),
    PRODUCT("PRODUCT");
    private String value;

    BookingType(String value) {
        this.value = value;
    }
}
