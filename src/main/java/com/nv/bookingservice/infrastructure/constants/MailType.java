package com.nv.bookingservice.infrastructure.constants;

public enum MailType {
    APPROVE_SERVICE("APPROVE_SERVICE"),
    REGISTER_MERCHANT("REGISTER_MERCHANT");

    private final String code;

    MailType(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}
