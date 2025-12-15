package com.nv.bookingservice.service;



import com.nv.bookingservice.api.view.ticket.TicketView;
import com.nv.bookingservice.infrastructure.ezcloud.payload.response.AvailabilityTicketResponse;

import java.util.List;

/**
 * @author Tieppv
 * @date 10/21/2025 - 3:30 PM
 * Description:
 */
public interface TicketService {
    void syncTicketEzCloud();

    AvailabilityTicketResponse searchTicketBySite(Integer siteId, String checkInDate, String langCode);

    List<TicketView> viewTicket(String bookingCode, String hashCode, String langCode);
}
