package com.nv.bookingservice.api.forms.product;

import lombok.Data;

import java.util.List;

@Data
public class MonthPriceForm {
    private Long productId;
    private List<DateForm> dates;

    @Data
    public static class DateForm {
        private Integer month;
        private Integer year;
    }
}
