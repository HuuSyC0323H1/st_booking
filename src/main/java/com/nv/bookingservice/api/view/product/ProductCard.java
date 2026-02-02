package com.nv.bookingservice.api.view.product;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class ProductCard{

    private Long id;

    private String name;

    private String thumbnailUrl;

    private BigDecimal listPrice;

    private BigDecimal discountedPrice ;

    private Integer discountPercent;

    private BigDecimal rate;

    private Long commentCount;

    private Integer bookedCount;

    private ProductTypeView productType;

    private String detailLink;
}

