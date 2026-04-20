package com.nv.bookingservice.infrastructure.ezcloud.payload.request;

import com.nv.bookingservice.api.forms.ticket.CreateBookingForm;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * @author Tieppv
 * @date 10/22/2025 - 5:46 AM
 * Description:
 */
@SuppressWarnings("java:S1068")
@Data
public class CreateBookingRequest {
    private Integer siteId;
    private String checkInDate;
    private String lang;
    private String currency;
    private String bookingName;
    private String note;
    private CreateBookingForm.Customer customer;
    private List<CreateBookingForm.Ticket> tickets;
    private Boolean requestInvoice;
    private CreateBookingForm.Invoice invoice;
    private List<CreateBookingForm.Coupon> coupons;
    private BigDecimal totalAmount;
    private BigDecimal paymentAmount;
    private String paymentMethod;
    private String paymentGatewayCode;
    private String paymentReturnUrl;
}
