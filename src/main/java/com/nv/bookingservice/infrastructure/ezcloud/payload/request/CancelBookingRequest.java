package com.nv.bookingservice.infrastructure.ezcloud.payload.request;

import lombok.Data;

/**
 * @author Tieppv
 * @date 10/22/2025 - 3:37 PM
 * Description:
 */
@SuppressWarnings("java:S1068")
@Data
public class CancelBookingRequest {
    private String bookingCode;
    private String customerEmail;
    private String note;
}
