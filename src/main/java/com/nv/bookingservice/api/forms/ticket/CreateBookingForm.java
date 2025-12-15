package com.nv.bookingservice.api.forms.ticket;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * @author Tieppv
 * @date 10/22/2025 - 5:30 AM
 * Description:
 */
@SuppressWarnings("java:S1068")
@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class CreateBookingForm {
    private Integer siteId;
    private String checkInDate;
    private String lang;
    private String currency;
    private String bookingName;
    private String note;
    private Customer customer;
    private List<Ticket> tickets;
    private Boolean requestInvoice;
    private Invoice invoice;
    private List<Coupon> coupons;
    private Double totalAmount;
    private Double paymentAmount;
    private String paymentMethod;
    private String paymentGatewayCode;
    private String paymentReturnUrl;
    private String channel;
    private String group;

    @Getter
    @Setter
    public static class Customer {
        private String name;
        private String phone;
        private String email;
        private String dateOfBirth;
        private String country;
        private String idCardNumber;
    }

    @Getter
    @Setter
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Ticket {
        private String serviceGroupTitle;
        private String serviceGroupId;
        private String serviceRateId;
        private String title;
        private Integer quantity;
        private String classify;
        private Double price;
        private Integer supplierId;
    }

    @Getter
    @Setter
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Invoice {
        private String address;
        private String companyName;
        private String taxCode;
        private String buyerName;
        private String email;
        private Integer type;
    }

    @Getter
    @Setter
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Coupon {
        private String giftCode;
        private Double discountAmount;
    }
}
