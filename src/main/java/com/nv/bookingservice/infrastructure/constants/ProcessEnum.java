package com.nv.bookingservice.infrastructure.constants;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Objects;

public enum ProcessEnum {

    WAIT_PROCESS_TICKET(0), // Chưa chạy cronJob Vé

    PROCESSED_TICKET(1), // Đã chạy cronJob Vé

    WAIT_PROCESS_TOUR(3), // Chưa chạy cronJob Tour

    PROCESSED_TOUR(4), // Đã chạy cronJob Tour

    END(5);

    private final Integer value;

    ProcessEnum(Integer value) {
        this.value = value;
    }

    @JsonValue
    public Integer getValue() {
        return value;
    }

    @JsonCreator
    public static ProcessEnum fromValue(Integer value) {
        for (ProcessEnum s : ProcessEnum.values()) {
            if (Objects.equals(s.getValue(), value)) {
                return s;
            }
        }
        return null;
    }
}
