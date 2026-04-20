package com.nv.bookingservice.api.forms.ticket;

import java.math.BigDecimal;

public interface CreatePayment {
    String getPaymentGatewayCode();
    String getPaymentMethod();
    String getType();
    CreateBookingForm.Customer getCustomer();
    BigDecimal getPaymentAmount();
    String getLang();
    String getChannel();
}
