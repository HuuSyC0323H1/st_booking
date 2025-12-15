package com.nv.bookingservice.service;



import com.nv.bookingservice.api.view.ticket.TicketLocationView;

import java.util.List;

/**
 * @author Tieppv
 * @date 10/21/2025 - 9:37 AM
 * Description:
 */
public interface TicketLocationService {
    List<TicketLocationView> getAll(String langCode);
    void syncTicketLocationEzCloud();
}
