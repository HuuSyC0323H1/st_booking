package com.nv.bookingservice.infrastructure.constants;

import lombok.Getter;

import java.io.Serializable;

/**
 * @author tungvd
 */
@Getter
public enum ResponseForWow implements Serializable {
    SUCCESS("0"),
    ERROR("1"),
    INVALID_REQUEST("300"),
    NOT_AUTHENTICATED("201"),
    INTERNAL_ERROR("302");

    private String value;

    private ResponseForWow(String value) {
        this.value = value;
    }
}
