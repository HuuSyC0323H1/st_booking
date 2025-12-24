package com.nv.bookingservice.infrastructure.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ProgramStatus {
    DRAFT(0),
    PENDING(1),
    RUNNING(2),
    REJECTED(3),
    STOPPED(4),
    FINISHED(5);
    private final int value;
    public static ProgramStatus fromValue(int value) {
        for (ProgramStatus status : values()) {
            if (status.value == value) return status;
        }
        throw new IllegalArgumentException("Invalid ProgramStatus value: " + value);
    }
}
