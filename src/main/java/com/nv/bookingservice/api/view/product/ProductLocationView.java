package com.nv.bookingservice.api.view.product;

import lombok.Data;

@Data
public class ProductLocationView {

    private Long id;

    private String idLocation;

    private String nameLocation;

    private Boolean isPlace;

    private String regionName;
}
