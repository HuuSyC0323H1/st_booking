package com.nv.bookingservice.infrastructure.constants;

public enum InvoiceStatus {
    PENDING(0),
    OUTPUTED(1);

    private final int value;

    InvoiceStatus(int value) {
        this.value = value;
    }

    public int getValue() {
        return value;
    }

    public static InvoiceStatus fromValue(int value) {
        for (InvoiceStatus status : InvoiceStatus.values()) {
            if (status.value == value) {
                return status;
            }
        }
        throw new IllegalArgumentException("Unknown InvoiceStatus value: " + value);
    }
}
