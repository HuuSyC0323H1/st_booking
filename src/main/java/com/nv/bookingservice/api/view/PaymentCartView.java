package com.nv.bookingservice.api.view;

import lombok.Data;

import java.util.List;

/**
 * @author Tieppv
 * @date 11/1/2025 - 4:33 AM
 * Description:
 */
@SuppressWarnings("java:S1068")
@Data
public class PaymentCartView {
    private String paymentData;
    private String orderCode;
    private List<String> orders;
}
