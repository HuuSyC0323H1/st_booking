package com.nv.bookingservice.api.forms.ticket;

import lombok.Data;

/**
 * @author Tieppv
 * @date 11/23/2025 - 10:55 PM
 * Description:
 */
@SuppressWarnings("java:S1068")
@Data
public class BookingTicketSuccessMailInfo {
    private String email;
    private String customerName;
    private String orderCode;
    private String orderDate;
    private String transactionNo;
    private String bookingCode;
    private String paymentAmount;
    private String paymentMethod;
    private String paymentDate;
    private String serviceName;
    private String ticketDetail;
    private String checkInDate;
    private String siteAddress;
    private String siteTime;
    private String htmlTicket;
}
