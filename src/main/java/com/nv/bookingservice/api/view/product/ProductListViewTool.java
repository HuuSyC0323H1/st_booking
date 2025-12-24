package com.nv.bookingservice.api.view.product;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ProductListViewTool {

    private String id;

    private String name;

    private String code;

    private String time;

    private String productTypeName;

    private BigDecimal price;

    private String priceText;

    private List<ProductPackageView> packages;

    private String createdBy;

    @JsonFormat(pattern = "dd-MM-yyyy HH:mm:ss")
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    private Integer status;
}