package com.nv.bookingservice.api.view;

import lombok.Data;

/**
 * @author Tieppv
 * @date 6/3/2025 - 5:06 PM
 * Description:
 */
@Data
public class PaymentTransactionView {
    private Long userId;
    private Long amount;
    private String orderCode;
    private String orderId;
    private String orderInfo;
    private Integer paymentStatus;
    private String paymentMethod;
    private String refId;
    private Long orderCreate;
    private String orderType;
    private String paymentGateway;
    private Integer callCheckRetry;
}
