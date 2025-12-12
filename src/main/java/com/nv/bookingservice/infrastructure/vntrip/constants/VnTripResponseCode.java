package com.nv.bookingservice.infrastructure.vntrip.constants;

import com.nv.bookingservice.api.view.VnTripResponse;
import com.nv.bookingservice.infrastructure.exception.ErrorCode;
import org.springframework.http.HttpStatus;

/**
 * @author Tieppv
 * @date 10/9/2025 - 10:38 AM
 * Description:
 */
public enum VnTripResponseCode implements ErrorCode {

    SUCCESS("SUCCESS", "Success", HttpStatus.OK),
    TOKEN_INVALID("TOKEN_INVALID", "Token is invalid", HttpStatus.UNAUTHORIZED),
    ORDER_NOT_FOUND("ORDER_NOT_FOUND", "Order not found", HttpStatus.NOT_FOUND),
    INTERNAL_ERROR("INTERNAL_ERROR", "Unexpected error", HttpStatus.INTERNAL_SERVER_ERROR);

    private final String code;
    private final String message;
    private final HttpStatus status;

    VnTripResponseCode(String code, String message, HttpStatus status) {
        this.code = code;
        this.message = message;
        this.status = status;
    }

    public VnTripResponse toResponse() {
        return new VnTripResponse(this);
    }

    @Override
    public String getCode() {
        return code;
    }

    @Override
    public String getMessage() {
        return message;
    }

    @Override
    public HttpStatus getStatus() {
        return status;
    }
}
