package com.nv.bookingservice.infrastructure.constants;

import lombok.Getter;

@Getter
public enum CartStatus {
    ACTIVE("ACTIVE"),
    ABANDONED("ABANDONED");

    private String value;

    CartStatus(String value) {
        this.value = value;
    }

    public String getVietnamese() {
        return switch (this) {
            case ACTIVE -> "Đang hoạt";
            case ABANDONED -> "Đã xác nhận";
        };
    }
}
