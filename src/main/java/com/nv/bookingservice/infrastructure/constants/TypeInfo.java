package com.nv.bookingservice.infrastructure.constants;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Objects;

public enum TypeInfo {

    GET_NAME_MERCHANT(0), // Lấy tên Merchant

    GET_USER_NAME(1); // Lấy tên người dùng

    private final Integer value;

    TypeInfo(Integer value) {
        this.value = value;
    }

    @JsonValue
    public Integer getValue() {
        return value;
    }

    @JsonCreator
    public static TypeInfo fromValue(Integer value) {
        for (TypeInfo s : TypeInfo.values()) {
            if (Objects.equals(s.getValue(), value)) {
                return s;
            }
        }
        return null;
    }
}
