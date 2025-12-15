package com.nv.bookingservice.infrastructure.rabbitmq.message;

import lombok.Data;

@SuppressWarnings("java:S1068")
@Data
public class PaymentTransactionMessage {
    private Long userId;

    private Long amount;

    private String orderCode;

    private String orderId;

    private String billId;

    private String orderInfo;

    private Integer paymentStatus;

    private String paymentMethod;

    private String refId;

    private Long orderCreate;

    private String orderType;

    private String paymentGateway;

    private String paymentDate;

    private String transactionNo;
}
