package com.nv.bookingservice.api.view.product;

import lombok.Data;

@Data
public class UnratedProductView {
    private Long id;
    private String name;
    private String code;
    private String imageUrl;
}
