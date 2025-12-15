package com.nv.bookingservice.api.view.ticket;

import lombok.Data;

/**
 * @author Tieppv
 * @date 11/3/2025 - 2:16 AM
 * Description:
 */
@SuppressWarnings("java:S1068")
@Data
public class CreateBookingView {
    private String bookingCode;
    private String paymentData;
    private String orderCode;
    private String orderId;
}
