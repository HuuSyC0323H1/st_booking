package com.nv.bookingservice.infrastructure.ezcloud.payload.request;

import lombok.Data;

/**
 * @author Tieppv
 * @date 10/22/2025 - 4:55 PM
 * Description:
 */
@SuppressWarnings("java:S1068")
@Data
public class SearchBookingRequest {
    private String[] bookingDates;
    private String[] checkInDates;
    private Integer[] siteIds;
    private String bookingCode;
    private String bookingStatus;
    private String bookingName;
    private String ticketStatus;
    private String langCode;
    private Integer size;
    private Integer page;
    private Integer orderBy;
}
