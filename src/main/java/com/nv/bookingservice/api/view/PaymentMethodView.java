package com.nv.bookingservice.api.view;

import lombok.Data;

import java.util.Date;

/**
 * @author Tieppv
 * @date 10/25/2025 - 8:45 AM
 * Description:
 */
@SuppressWarnings("java:S1068")
@Data
public class PaymentMethodView {
    private Long id;
    private String name;
    private String methodCode;
    private String createdBy;
    private Date createdAt;
    private String logoUri;
    private Integer paymentGatewayId;
    private String langCode;
}
