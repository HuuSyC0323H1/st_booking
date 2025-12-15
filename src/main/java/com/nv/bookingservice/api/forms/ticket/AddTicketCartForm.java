package com.nv.bookingservice.api.forms.ticket;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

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
    private Integer siteId;
    private String siteName;
    private String checkInDate;
    private String lang;
    private String currency;
    private Double totalAmount;
    private List<CreateBookingForm.Ticket> tickets;
}
