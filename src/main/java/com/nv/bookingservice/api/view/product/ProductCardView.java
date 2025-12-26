package com.nv.bookingservice.api.view.product;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class ProductCardView {

    private Long id;

    private String name;

    private String thumbnailUrl;

    private BigDecimal listPrice;

    private Integer discountPercent;

    private BigDecimal rate;

    private Long commentCount;

    private Integer distance;

    private String distanceText;

    private ProductTypeView productType;
}
