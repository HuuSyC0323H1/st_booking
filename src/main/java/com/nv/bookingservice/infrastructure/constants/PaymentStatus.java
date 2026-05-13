package com.nv.bookingservice.infrastructure.constants;

import lombok.Getter;

/**
 * @author Tieppv
 * @date 10/29/2025 - 9:22 AM
 * Description:
 */
@Getter
public enum PaymentStatus {
    AWAIT_UPDATE(-1),   // chờ cập nhật
    PENDING(0),         // chờ thành toán
    SUCCESS(1),         // thanh toán thành công
    FAILED(2),          // thanh toán thất bại
    NO_REFUND(3),       // chưa hoàn tiền
    REFUNDED(4),        // đã hoàn tiền
    AWAIT_REFUNDED(6),  // chờ hoàn tiền
    CANCELED(5);

    private Integer value;

    PaymentStatus(Integer value) {
        this.value = value;
    }

    public static PaymentStatus fromValue(Integer value) {
        if (value == null) {
            return null;
        }
        for (PaymentStatus status : values()) {
            if (status.value.equals(value)) {
                return status;
            }
        }
        throw new IllegalArgumentException("Invalid PaymentStatus value: " + value);
    }

    public String getVietnamese() {
        return switch (this) {
            case PENDING -> "Chờ thành toán";
            case SUCCESS -> "Đã thanh toán";
            case FAILED -> "Thánh toán thất bại";
            case NO_REFUND -> "Chưa hoàn tiền";
            case REFUNDED -> "Đã hoàn tiền";
            case CANCELED -> "Đã huỷ";
            case AWAIT_REFUNDED -> "Chờ hoàn tiền";
            default -> "Đã xuất vé";
        };
    }
}
