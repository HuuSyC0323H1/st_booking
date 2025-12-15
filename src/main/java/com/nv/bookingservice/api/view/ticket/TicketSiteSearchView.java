package com.nv.bookingservice.api.view.ticket;

import lombok.Data;

import java.util.List;

/**
 * @author Tieppv
 * @date 10/21/2025 - 9:53 PM
 * Description:
 */
@SuppressWarnings("java:S1068")
@Data
public class TicketSiteSearchView {
    private Integer id;

    private String name;

    private String type;

    private String country;

    private String city;

    private String district;

    private String area;

    private String address;

    private Double lat;

    private Double lng;

    private String image;

    private String currency;

    private Double defaultPriceFrom;

    private Double priceFrom;

    private String dateFrom;

    private String chain;

    private String description;

    private String paymentPolicy;

    private String cancellationPolicy;

    private String sitePolicy;

    private String openingTime;

    private String closingTime;

    private List<String> images;

    private List<String> thumbs;

    private Long bookingCount;
}
