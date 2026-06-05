package com.nv.bookingservice.infrastructure.constants;

import lombok.Getter;

/**
 * @author Tieppv
 * @date 10/29/2025 - 9:52 AM
 * Description:
 */
@Getter
public enum BookingOrderStatus {
    AWAIT_CONFIRM("AWAIT_CONFIRM"),
    CONFIRM("CONFIRM"),
    CANCELED("CANCELED"),
    WAIT_EXPORT_INVOICED("WAIT_EXPORT_INVOICED"),
    INVOICED("INVOICED"),
    EXPORT_TICKET("999"),
    WAIT_REFUND("WAIT_REFUND"),
    REFUND("REFUND"),;

    private String value;

    BookingOrderStatus(String value) {
        this.value = value;
    }

    public static BookingOrderStatus fromValue(String value) {
        if (value == null) return null;

        for (BookingOrderStatus status : values()) {
            if (status.value.equals(value)) {
                return status;
            }
        }
        return null;
    }

    public String getVietnamese() {
        return switch (this) {
            case AWAIT_CONFIRM -> "Chờ xác nhận";
            case CONFIRM -> "Đã xác nhận";
            case CANCELED -> "Đã hủy";
            case WAIT_EXPORT_INVOICED -> "Chờ xuất hóa đơn";
            case INVOICED -> "Đã xuất hóa đơn";
            case EXPORT_TICKET -> "Đã xuất vé";
            case WAIT_REFUND -> "Chờ hoàn tiền";
            case REFUND -> "Đã hoàn tiền";
        };
    }
}
