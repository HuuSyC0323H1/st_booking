package com.nv.bookingservice.infrastructure.constants;

import lombok.Getter;

/**
 * @author Tieppv
 * @date 5/30/2025 - 4:12 PM
 * Description:
 */
@Getter
public enum OrderStatus {
    PENDING(0),
    IN_PROGRESS(1),
    COMPLETED(2),
    CANCELLED(3),
    FAILED(4);

    private final Integer value;

    OrderStatus(Integer value) {
        this.value = value;
    }
}
