package com.nv.bookingservice.service;

import com.nv.bookingservice.api.view.ticket.TicketSiteSearchSuggestView;
import com.nv.bookingservice.api.view.ticket.TicketSiteSearchView;
import org.springframework.data.domain.Page;


/**
 * @author Tieppv
 * @date 10/21/2025 - 1:44 PM
 * Description:
 */
public interface TicketSiteService {
    void syncTicketSiteEzCloud();
    Page<TicketSiteSearchView> search(String keyword, Long[] locationIds, Double[] prices, Long[] types, String langCode, Integer size,
                                      Integer page, Integer orderBy);

    TicketSiteSearchView getDetail(Integer siteId, String langCode);

    Page<TicketSiteSearchSuggestView> suggestSearch(String keyword, Integer page, Integer size);
}
