package com.nv.bookingservice.api.view.product;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.math.BigDecimal;

@Data
@JsonInclude(JsonInclude.Include.ALWAYS)
public class ProductInspirationPlaces {
    private Long id;
    private String name;
    private String image;
    private String address;
    private BigDecimal rate;
    private Boolean isShow;
    private Long commentCount;
    private BigDecimal listPrice;
    private String locationId;
    private Integer discountPercent;
    private ProductTypeView productType;
    private Boolean isLike;
}
