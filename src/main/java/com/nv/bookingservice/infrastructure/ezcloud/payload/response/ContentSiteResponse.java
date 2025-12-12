package com.nv.bookingservice.infrastructure.ezcloud.payload.response;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * @author Tieppv
 * @date 10/20/2025 - 10:58 PM
 * Description:
 */
@SuppressWarnings("java:S1068")
@Getter
@Setter
public class ContentSiteResponse {
    private Integer total;
    private List<SiteItem> sites;

    @Getter
    @Setter
    public static class SiteItem {
        private Long id;
        private String name;
        private String type;
        private String chain;
        private String country;
        private String city;
        private String district;
        private String area;
        private String address;
        private Double lat;
        private Double lng;
        private String description;
        private String paymentPolicy;
        private String cancellationPolicy;
        private String sitePolicy;
        private String openingTime;
        private String closingTime;
        private List<String> images;
        private List<String> thumbs;
    }
}
