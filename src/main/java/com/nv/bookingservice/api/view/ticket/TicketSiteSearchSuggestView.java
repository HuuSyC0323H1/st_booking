package com.nv.bookingservice.api.view.ticket;

import lombok.Data;

/**
 * @author Tieppv
 * @date 11/21/2025 - 9:28 AM
 * Description:
 */
@SuppressWarnings("java:S1068")
@Data
public class TicketSiteSearchSuggestView {
    private Long id;
    private Long siteId;
    private String name;
    private String location;

    public TicketSiteSearchSuggestView(Long id, Long siteId, String name, String location) {
        this.id = id;
        this.siteId = siteId;
        this.name = name;
        this.location = location;
    }
}
