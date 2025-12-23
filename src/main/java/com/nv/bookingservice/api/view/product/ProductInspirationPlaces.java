package com.nv.bookingservice.api.view.product;

import lombok.Data;

@Data
public class ProductInspirationPlaces {
    private String id;
    private String name;
    private String image;
    private String address;
    private Float rate;
    private Long commentCount;
    private Long listPrice;
    private String locationId;

}
