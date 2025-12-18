package com.nv.bookingservice.api.view.sale_services;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class SaleOpenDetail {
    private Long id;
    private String name;
    private LocalDate startDate;
    private LocalDate endDate;
    private LocalDate startHour;
    private Integer status;
    private List<detailProgram> detailProgramList;

    public class detailProgram{
        private LocalDate programStartDate;
        private LocalDate programEndDate;
        private String programHour;
        private String objectName;
        private String ticketQuantity;
        private String listPrice;

    }

}
