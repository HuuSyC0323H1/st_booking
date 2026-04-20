package com.nv.bookingservice.api.forms.ticket;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.nv.bookingservice.infrastructure.constants.Message;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * @author Tieppv
 * @date 10/31/2025 - 1:26 PM
 * Description:
 */
@SuppressWarnings("java:S1068")
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class AddTicketCartForm {
    @NotBlank(message = Message.NOT_EMPTY)
    private String type;
    private Integer siteId;
    private String siteName;
    private String checkInDate;
    private String lang;
    private String currency;
    private BigDecimal totalAmount;
    private List<CreateBookingForm.Ticket> tickets;
    private List<CreateBookingForm.Order> orders;
    private List<CreateBookingForm.Coupon> coupons;
}
