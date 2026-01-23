package com.nv.bookingservice.api.view.sale_services;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
@JsonInclude(JsonInclude.Include.ALWAYS)
public class SaleOpenViewList {
    private Long id;
    private String name;
    private String code;
    private String serviceType;
    private List<String> packageAppliedName;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd-MM-yyyy")
    private LocalDate startDate;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd-MM-yyyy")
    private LocalDate endDate;
    @JsonProperty("supplier")
    private String createdBy;
    private BigDecimal minPrice;
    private BigDecimal maxPrice;
    private Integer status;
}
