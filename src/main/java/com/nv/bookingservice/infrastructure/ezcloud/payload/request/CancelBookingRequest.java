package com.nv.bookingservice.infrastructure.ezcloud.payload.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author Tieppv
 * @date 10/22/2025 - 3:37 PM
 * Description:
 */
@SuppressWarnings("java:S1068")
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CancelBookingRequest {
    private String bookingCode;
    private String orderCode;
    private String customerEmail;
    private String note;
    private String type;
}
