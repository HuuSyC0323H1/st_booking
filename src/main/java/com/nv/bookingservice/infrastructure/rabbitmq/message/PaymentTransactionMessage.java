package com.nv.bookingservice.infrastructure.rabbitmq.message;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@SuppressWarnings("java:S1068")
@Data
@AllArgsConstructor
@NoArgsConstructor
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

    public PaymentTransactionMessage(String ord123456, String trans789, String now, Integer status, Long amount) {
        this.orderCode = ord123456;
        this.transactionNo = trans789;
        this.paymentDate = now;
        this.paymentStatus = status;
        this.amount = amount;
    }
}
