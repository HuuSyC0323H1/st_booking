package com.nv.bookingservice.api.forms;

import lombok.Data;

/**
 * @author Tieppv
 * @date 10/25/2025 - 10:28 AM
 * Description:
 */
@SuppressWarnings("java:S1068")
@Data
public class CreatePaymentForm {
    private Long userId;

    private String username;

    private String mobile;

    private String email;

    private String fullname;

    private String orderCode;

    private String orderType;

    private String vnpOrderTypeCode;

    private String orderInfo;

    private Long amount;

    private String paymentGWCode;

    private String paymentMethodCode;

    private String langCode;

    private Long discount;

    private String channel;
}
