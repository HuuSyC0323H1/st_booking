package com.nv.bookingservice.api.view.product;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductView {

    private Long id;
    private Long productTypeId;
    private String productTypeName;

    private String name;
    private String code;

    private LocalDate startDate;
    private LocalDate endDate;
    private String startHour;

    private Integer status;
    private Integer timeDay;
    private Integer timeNight;
    private BigDecimal rate;
    private Long commentCount;

    private String shortDescription;
    private String description;

    private List<String> thumbnail;
    private String video;

    private Boolean isTrend;
    private Boolean isShow;

    private LocalDateTime createdAt;
    private String createdBy;
    private LocalDateTime updatedAt;
    private String updatedBy;
}
