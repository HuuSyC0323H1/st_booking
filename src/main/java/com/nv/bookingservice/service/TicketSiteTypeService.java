package com.nv.bookingservice.service;


import com.nv.bookingservice.api.view.ticket.TicketSiteTypeView;

import java.util.List;

/**
 * @author Tieppv
 * @date 10/21/2025 - 3:09 PM
 * Description:
 */
public interface TicketSiteTypeService {
    void syncTicketTypeEzCloud();

    List<TicketSiteTypeView> getListTicketSiteType(String langCode);
}
