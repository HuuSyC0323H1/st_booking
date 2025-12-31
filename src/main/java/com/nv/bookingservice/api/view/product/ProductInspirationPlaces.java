package com.nv.bookingservice.api.view.product;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.ALWAYS)
public class ProductInspirationPlaces {
    private Long id;
    private String name;
    private String image;
    private String address;
    private Float rate;
    private Boolean isHide;
    private Long commentCount;
    private Long listPrice;
    private String locationId;
    private Integer discountPercent;
    private ProductTypeView productType;
}
