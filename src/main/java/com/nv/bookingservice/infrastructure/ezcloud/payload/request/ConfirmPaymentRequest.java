package com.nv.bookingservice.infrastructure.ezcloud.payload.request;

import lombok.Data;

import java.math.BigDecimal;

/**
 * @author Tieppv
 * @date 10/23/2025 - 4:25 AM
 * Description:
 */
@SuppressWarnings("java:S1068")
@Data
public class ConfirmPaymentRequest {
    private String bookingCode;
    private String customerEmail;
    private BigDecimal amount;
    private String paymentMethod;
    private String transactionNo;
    private String transactionDate;
    private String note;
}
