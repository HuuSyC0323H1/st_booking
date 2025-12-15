package com.nv.bookingservice.api.view.ticket;

import lombok.Data;

/**
 * @author Tieppv
 * @date 10/21/2025 - 9:26 AM
 * Description:
 */
@SuppressWarnings("java:S1068")
@Data
public class TicketLocationView {
    private Long id;
    private Integer type;
    private Integer parent;
    private String name;
}
