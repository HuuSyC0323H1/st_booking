package com.nv.bookingservice.infrastructure.constants;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Objects;

public enum BookingOrderCustomerStatus {

    WAIT_PAYMENT(0), // Chờ thanh toán

    PAYMENT(1), // Đã thanh toán

    UPDATED(2); // Chờ cập nhật

    private final Integer value;

    BookingOrderCustomerStatus(Integer value) {
        this.value = value;
    }

    @JsonValue
    public Integer getValue() {
        return value;
    }

    @JsonCreator
    public static BookingOrderCustomerStatus fromValue(Integer value) {
        for (BookingOrderCustomerStatus s : BookingOrderCustomerStatus.values()) {
            if (Objects.equals(s.getValue(), value)) {
                return s;
            }
        }
        return null;
    }
}
