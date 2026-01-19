package com.nv.bookingservice.api.view.product;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductListViewTool {

    private String id;

    private String name;

    private String code;

    private Integer timeDay;

    private Integer timeNight;

    private String productTypeName;

    private BigDecimal price;

    private Boolean isShow;

    private List<ProductPackageView> packages;

    private String createdBy;

    private String merchantName;

    @JsonFormat(pattern = "dd-MM-yyyy HH:mm:ss")
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    private Integer status;
}