package com.nv.bookingservice.api.forms.ticket;

import lombok.Data;

/**
 * @author Tieppv
 * @date 11/23/2025 - 10:43 PM
 * Description:
 */
@SuppressWarnings("java:S1068")
@Data
public class BookingTicketMailInfo {
    private String orderCode;
    private String email;
    private String serviceName;
    private String checkInDate;
    private String ticketDetail;
    private String totalPrice;
    private String status;
    private String paymentDeadline;
}
