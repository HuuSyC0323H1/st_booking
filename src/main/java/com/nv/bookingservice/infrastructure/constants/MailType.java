package com.nv.bookingservice.infrastructure.constants;

public enum MailType {
    APPROVE_SERVICE("APPROVE_SERVICE"),
    SERVICE_SUCCESS_MERCHANT("SERVICE_SUCCESS_MERCHANT"),
    SERVICE_FAIL_MERCHANT("SERVICE_FAIL_MERCHANT"),
    APPROVE_PROGRAM("APPROVE_PROGRAM"),
    PROGRAM_SUCCESS_MERCHANT("PROGRAM_SUCCESS_MERCHANT"),
    REJECT_PROGRAM_MERCHANT("REJECT_PROGRAM_MERCHANT"),
    REGISTER_MERCHANT("REGISTER_MERCHANT");
    private final String code;

    MailType(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}