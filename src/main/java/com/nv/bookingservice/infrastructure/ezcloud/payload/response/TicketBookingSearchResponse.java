package com.nv.bookingservice.infrastructure.ezcloud.payload.response;

import com.nv.bookingservice.api.forms.ticket.CreateBookingForm;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * @author Tieppv
 * @date 10/22/2025 - 4:37 PM
 * Description:
 */
@SuppressWarnings("java:S1068")
@Data
public class TicketBookingSearchResponse {
    private Integer total;
    private List<Booking> bookings;

    @Getter
    @Setter
    public static class Booking {
        private String bookingCode;
        private String bookingStatus;
        private String ticketStatus;
        private Integer ticketCount;
        private String createdDate;
        private Integer siteId;
        private String checkInDate;
        private String lang;
        private String currency;
        private String bookingName;
        private String totalAmount;
        private CreateBookingForm.Customer customer;
    }
}
