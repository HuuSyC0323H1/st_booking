package com.nv.bookingservice.infrastructure.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Objects;

@Getter
@AllArgsConstructor
public enum ProgramStatus {
    DRAFT(0),
    PENDING(1),
    RUNNING(2),
    REJECTED(3),
    STOPPED(4),
    FINISHED(5);
    private final Integer value;
    public static ProgramStatus fromValue(Integer value) {
        for (ProgramStatus status : values()) {
            if (Objects.equals(status.value, value)) return status;
        }
        throw new IllegalArgumentException("Invalid ProgramStatus value: " + value);
    }
}
