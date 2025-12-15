package com.nv.bookingservice.service.impl;

import com.nv.bookingservice.api.view.ticket.TicketView;
import com.nv.bookingservice.infrastructure.ezcloud.payload.request.SearchAvailabilityTicketRequest;
import com.nv.bookingservice.infrastructure.ezcloud.payload.response.AvailabilityTicketResponse;
import com.nv.bookingservice.infrastructure.proxy.EzCloudProxy;
import com.nv.bookingservice.service.TicketService;
import com.nv.bookingservice.utils.PriceUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.OptionalDouble;

/**
 * @author Tieppv
 * @date 10/21/2025 - 3:32 PM
 * Description:
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class TicketServiceImpl implements TicketService {
    private final EzCloudProxy ezCloudProxy;

    @Value("${ezcloud.markup.price.percent}")
    private String ezMarkupPricePercent;

    @Override
    public void syncTicketEzCloud() {
        //Sync Ticket
    }

    @Override
    public AvailabilityTicketResponse searchTicketBySite(Integer siteId, String checkInDate, String langCode) {
        SearchAvailabilityTicketRequest request = new SearchAvailabilityTicketRequest();
        request.setSiteId(siteId);
        request.setCheckInDate(checkInDate);
        request.setLang(langCode);
        AvailabilityTicketResponse response = ezCloudProxy.searchAvailabilityTicket(request);
        float makeUpPrice = Float.parseFloat(ezMarkupPricePercent);
        if (response != null && makeUpPrice > 0) {
            List<AvailabilityTicketResponse.TicketRes> ticketResList = new ArrayList<>();
            response.getTickets().forEach(ticket -> {
                ticket.getServiceRates().forEach(sr -> {
                    double defaultPrice = PriceUtils.addMakeupPrice(sr.getDefaultPrice(), ezMarkupPricePercent);
                    double price = PriceUtils.addMakeupPrice(sr.getPrice(), ezMarkupPricePercent);
                    sr.setDefaultPrice(defaultPrice);
                    sr.setPrice(price);
                });

                OptionalDouble priceOpt = ticket.getServiceRates().stream()
                        .filter(sr -> "ADL".equals(sr.getClassify()))
                        .mapToDouble(AvailabilityTicketResponse.ServiceRateRes::getPrice)
                        .min();

                if (priceOpt.isEmpty()) {
                    priceOpt = ticket.getServiceRates().stream()
                            .mapToDouble(AvailabilityTicketResponse.ServiceRateRes::getPrice)
                            .min();
                }

                ticket.setPriceGroupFrom(priceOpt.orElse(0.0));

                ticketResList.add(ticket);
            });

            response.setTickets(ticketResList);
        }
        return response;
    }

    @Override
    public List<TicketView> viewTicket(String bookingCode, String hashCode, String langCode) {
        return ezCloudProxy.viewTicket(bookingCode, hashCode, langCode);
    }
}
