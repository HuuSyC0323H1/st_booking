package com.nv.bookingservice.api.view;

import lombok.Data;

import java.util.List;

/**
 * @author Tieppv
 * @date 10/25/2025 - 8:44 AM
 * Description:
 */
@SuppressWarnings("java:S1068")
@Data
public class PaymentGatewayView {
    private Long id;
    private String name;
    private String logoUri;
    private String code;
    private Integer status;
    private List<PaymentMethodView> paymentMethods;
    private String langCode;
}
