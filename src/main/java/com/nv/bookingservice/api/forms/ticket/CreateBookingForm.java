package com.nv.bookingservice.api.forms.ticket;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.nv.bookingservice.infrastructure.constants.Message;
import com.nv.bookingservice.infrastructure.validate.InvoiceRequired;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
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
@InvoiceRequired
public class CreateBookingForm {
    private Integer siteId;
    private Integer productId;
    @NotBlank(message = Message.NOT_EMPTY)
    private String type;              //  TICKET: đặt vé ezCloud theo siteId       PRODUCT:  đặt vé dịch vụ theo productId
    @NotBlank(message = Message.NOT_EMPTY)
    private String checkInDate;
    @NotBlank(message = Message.NOT_EMPTY)
    private String langCode;
    private String currency;
    @NotBlank(message = Message.NOT_EMPTY)
    private String bookingName;
    private String note;

    @Valid
    private Customer customer;
    private List<Ticket> tickets;
    @NotNull(message = Message.NOT_NULL)
    private Boolean requestInvoice;
    private Invoice invoice;
    private List<Coupon> coupons;
    @NotNull(message = Message.NOT_NULL)
    private Double totalAmount;
    @NotNull(message = Message.NOT_NULL)
    private Double paymentAmount;
    @NotBlank(message = Message.NOT_EMPTY)
    private String paymentMethod;
    @NotBlank(message = Message.NOT_EMPTY)
    private String paymentGatewayCode;
    @NotBlank(message = Message.NOT_EMPTY)
    private String paymentReturnUrl;
    @NotBlank(message = Message.NOT_EMPTY)
    private String channel;                // WEB || APP
    private String group;

    @Getter
    @Setter
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Customer {
        private String name;
        @NotBlank(message = Message.NOT_EMPTY)
        private String firstName;
        @NotBlank(message = Message.NOT_EMPTY)
        private String lastName;
        @NotBlank(message = Message.NOT_EMPTY)
        private String phone;
        @NotBlank(message = Message.NOT_EMPTY)
        private String email;
        private String note;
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
        @NotBlank(message = Message.NOT_EMPTY)
        private String address;
        @NotBlank(message = Message.NOT_EMPTY)
        private String companyName;
        @NotBlank(message = Message.NOT_EMPTY)
        private String taxCode;

        private String buyerName;
        @NotBlank(message = Message.NOT_EMPTY)
        private String email;
        @NotNull(message = Message.NOT_NULL)
        private Integer type;        // 0: Doanh nghiệp        1: Cá nhân
    }

    @Getter
    @Setter
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Coupon {
        private String giftCode;
        private Double discountAmount;
    }
}
