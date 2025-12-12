package com.nv.bookingservice.infrastructure.ezcloud.payload.response;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * @author Tieppv
 * @date 10/21/2025 - 6:06 AM
 * Description:
 */
@SuppressWarnings("java:S1068")
@Data
public class AvailabilityTicketResponse {
    private Integer id;
    private String currency;
    private List<TicketRes> tickets;

    @Getter
    @Setter
    public static final class TicketRes {
        private String serviceGroupId;
        private String title;
        private String description;
        private String descriptionShort;
        private Double priceGroupFrom;
        private List<ServiceRateRes> serviceRates;
    }

    @Getter
    @Setter
    public static final class ServiceRateRes {
        private String serviceRateId;
        private Double defaultPrice;
        private Double price;
        private Integer dailyQuantity;
        private Integer saleQuantity;
        private Integer unitQuantity;
        private Integer minTicketBooking;
        private Integer maxTicketBooking;
        private String title;
        private String classify;
        private String description;
        private String descriptionShort;
        private Integer supplierId;
    }
}
