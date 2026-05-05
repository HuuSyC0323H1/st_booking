package com.nv.bookingservice.api.forms.ticket;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreatePaymentImpl implements CreatePayment {
    private String paymentGatewayCode;
    private String paymentMethod;
    private String type;
    private CreateBookingForm.Customer customer;
    private BigDecimal paymentAmount;
    private String lang;
    private String channel;
}
