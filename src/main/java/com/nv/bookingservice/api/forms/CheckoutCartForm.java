package com.nv.bookingservice.api.forms;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.nv.bookingservice.api.forms.ticket.CreateBookingForm;
import com.nv.bookingservice.api.forms.ticket.CreatePayment;
import com.nv.bookingservice.model.document.Cart;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * @author Tieppv
 * @date 11/1/2025 - 4:16 AM
 * Description:
 */
@Data
@SuppressWarnings("java:S1068")
@JsonIgnoreProperties(ignoreUnknown = true)
public class CheckoutCartForm implements CreatePayment {
    private CreateBookingForm.Customer customer;
    private Boolean requestInvoice;
    private CreateBookingForm.Invoice invoice;
    private BigDecimal totalAmount;
    private BigDecimal paymentAmount;
    private List<Cart.Item> items;
    private String channel;
    private String currency;
    private String note;
    private String paymentMethod;
    private String paymentGatewayCode;
    private String lang;
    private String type;
    private Boolean isConfirm;
}
