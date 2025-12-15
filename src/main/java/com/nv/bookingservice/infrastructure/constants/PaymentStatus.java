package com.nv.bookingservice.infrastructure.constants;

import lombok.Getter;

/**
 * @author Tieppv
 * @date 10/29/2025 - 9:22 AM
 * Description:
 */
@Getter
public enum PaymentStatus {
    PENDING(0),
    SUCCESS(1),
    FAILED(2);

    private Integer value;

    PaymentStatus(Integer value) {
        this.value = value;
    }
}
