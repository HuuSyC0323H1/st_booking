package com.nv.bookingservice.api.forms.ticket;

public interface CreatePayment {
    String getPaymentGatewayCode();
    String getPaymentMethod();
    String getType();
    CreateBookingForm.Customer getCustomer();
    Double getPaymentAmount();
    String getLang();
    String getChannel();
}
