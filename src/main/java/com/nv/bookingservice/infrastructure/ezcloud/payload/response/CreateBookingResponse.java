package com.nv.bookingservice.infrastructure.ezcloud.payload.response;

import lombok.Data;

/**
 * @author Tieppv
 * @date 10/22/2025 - 5:50 AM
 * Description:
 */
@SuppressWarnings("java:S1068")
@Data
public class CreateBookingResponse {
    private Integer resCode;
    private String bookingCode;
    private String message;

    public CreateBookingResponse(Integer resCode, String bookingCode, String message) {
        this.resCode = resCode;
        this.bookingCode = bookingCode;
        this.message = message;
    }

    public CreateBookingResponse() {
    }
}
