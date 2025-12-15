package com.nv.bookingservice.api.view.ticket;

import lombok.Data;

/**
 * @author Tieppv
 * @date 10/21/2025 - 9:25 AM
 * Description:
 */
@SuppressWarnings("java:S1068")
@Data
public class TicketView {
    private String code;
    private Double price;
    private String currency;
    private String checkInDate;
    private String invoiceCode;
    private String serviceRateId;
    private String serviceRateTitle;
    private String serviceGroupTitle;
    private String flex1;
    private String flex2;
    private String classify;
    private String logo;
    private String bookingCode;
    private String bookingRefCode;
    private String supplierName;
    private String supplierHotline;
    private String supplierLogo;
    private String content;
}
