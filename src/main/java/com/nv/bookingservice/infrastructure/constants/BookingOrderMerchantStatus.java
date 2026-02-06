package com.nv.bookingservice.infrastructure.constants;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Objects;

public enum BookingOrderMerchantStatus {

    WAIT_PAYMENT(0), // Chờ thanh toán

    PAYMENT(1); // Đã thanh toán

    private final Integer value;

    BookingOrderMerchantStatus(Integer value) {
        this.value = value;
    }

    @JsonValue
    public Integer getValue() {
        return value;
    }

    @JsonCreator
    public static BookingOrderMerchantStatus fromValue(Integer value) {
        for (BookingOrderMerchantStatus s : BookingOrderMerchantStatus.values()) {
            if (Objects.equals(s.getValue(), value)) {
                return s;
            }
        }
        return null;
    }
}
