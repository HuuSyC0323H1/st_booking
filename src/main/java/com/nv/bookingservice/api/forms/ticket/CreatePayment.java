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

    void setChannel(String channel);
    void setLang(String lang);
    void setPaymentAmount(BigDecimal paymentAmount);
    void setCustomer(CreateBookingForm.Customer customer);
    void setType(String type);
    void setPaymentMethod(String paymentMethod);
    void setPaymentGatewayCode(String paymentGatewayCode);
}
