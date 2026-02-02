package com.nv.bookingservice.infrastructure.constants;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Objects;

public enum BookingOrderServiceStatus {

    WAITING_FOR_TICKET_ISSUANCE(0), // Chờ xuất vé

    TICKET_ISSUED(1), // Đã xuất vé

    WAITING_FOR_DEPARTURE(2),  // Chờ khởi hành

    DEPARTED(3), // Đã khởi hành

    END(4); // Kết thúc

    private final Integer value;

    BookingOrderServiceStatus(Integer value) {
        this.value = value;
    }

    @JsonValue
    public Integer getValue() {
        return value;
    }

    @JsonCreator
    public static BookingOrderServiceStatus fromValue(Integer value) {
        for (BookingOrderServiceStatus s : BookingOrderServiceStatus.values()) {
            if (Objects.equals(s.getValue(), value)) {
                return s;
            }
        }
        return null;
    }
}
