package com.nv.bookingservice.infrastructure.constants;

import lombok.Getter;

/**
 * @author Tieppv
 * @date 5/21/2026 - 11:12 AM
 * Description:
 */
@Getter
public enum RefundRequestStatus {
    PENDING(0),
    AWAIT_PAYMENT(1),
    PAID(2);

    private final Integer value;

    RefundRequestStatus(Integer value) {
        this.value = value;
    }
}
