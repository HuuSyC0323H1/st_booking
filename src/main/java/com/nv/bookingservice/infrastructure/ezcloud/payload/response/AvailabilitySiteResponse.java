package com.nv.bookingservice.infrastructure.ezcloud.payload.response;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * @author Tieppv
 * @date 10/21/2025 - 5:42 AM
 * Description:
 */
@SuppressWarnings("java:S1068")
@Data
public class AvailabilitySiteResponse {
    private Integer total;
    private List<SiteItem> sites;

    @Getter
    @Setter
    public static final class SiteItem {
        private Long id;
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
    }
}
