package com.nv.bookingservice.api.forms.product;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class CustomerPriceFormUpdate {
    private Long id;

    private Long objectId;

    private Integer quantity;

    private Integer type;

    private Integer unit;

    private Integer pricingMethod;

    private BigDecimal price;
}
