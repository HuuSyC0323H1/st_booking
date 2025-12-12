package com.nv.bookingservice.infrastructure.ezcloud.payload.response;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * @author Tieppv
 * @date 10/21/2025 - 5:20 AM
 * Description:
 */
@SuppressWarnings("java:S1068")
@Getter
@Setter
public class ContentTicketResponse {
    private String serviceGroupId;
    private String title;
    private String description;
    private String descriptionShort;
    private List<ServiceRateRes> serviceRates;

    @Getter
    @Setter
    public static final class ServiceRateRes {
        private String serviceRateId;
        private String title;
        private String classify;
        private String description;
        private String descriptionShort;
        private Integer supplierId;
        private String dayOfWeek;
        private String startDate;
        private String endDate;
        private Double defaultPrice;
    }
}
