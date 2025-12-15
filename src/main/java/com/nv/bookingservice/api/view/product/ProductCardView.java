package com.nv.bookingservice.api.view.product;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class ProductCardView {

    private Long id;

    private String name;

    private String thumbnailUrl;

    private BigDecimal minPrice;

    private Integer discountPercent;

    private Double rate;

    private Integer commentCount;

    private Integer bookedCount;

    private String tag;
}
