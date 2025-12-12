package com.nv.bookingservice.infrastructure.ezcloud.payload.request;

import lombok.Data;

/**
 * @author Tieppv
 * @date 10/21/2025 - 6:04 AM
 * Description:
 */
@SuppressWarnings("java:S1068")
@Data
public class SearchAvailabilityTicketRequest {
    private Integer siteId;
    private String checkInDate;
    private String lang;
}
