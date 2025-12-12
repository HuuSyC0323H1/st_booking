package com.nv.bookingservice.infrastructure.constants;

import lombok.Getter;

/**
 * @author Tieppv
 * @date 10/29/2025 - 9:52 AM
 * Description:
 */
@Getter
public enum BookingOrderStatus {
    AWAIT_PAYMENT("AWAIT_PAYMENT"),
    PAID("PAID"),
    CANCELED("CANCELED"),
    COMPLETED("COMPLETED");

    private String value;

    BookingOrderStatus(String value) {
        this.value = value;
    }

    public String getVietnamese() {
        return switch (this) {
            case AWAIT_PAYMENT -> "Chờ thanh toán";
            case PAID -> "Đã thanh toán";
            case CANCELED -> "Đã hủy";
            case COMPLETED -> "Hoàn thành";
        };
    }
}
