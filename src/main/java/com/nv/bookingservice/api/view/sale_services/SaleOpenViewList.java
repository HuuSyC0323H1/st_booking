package com.nv.bookingservice.api.view.sale_services;

import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class SaleOpenViewList {
    private Long id;
    private String name;
    private String code;
    private String serviceType;
    private List<packageView> packageAppliedName;
    private LocalDate startDate;
    private LocalDate endDate;
    private String duration;
    private String supplier;
    private Long price;
    private Integer status;


    @Data
    public class packageView{
        private String name;
    }
}
