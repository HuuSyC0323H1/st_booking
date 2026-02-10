package com.nv.bookingservice.api.view.product;

import lombok.Data;

import java.time.LocalDate;

@Data
public class UnratedProductView {
    private Long id;
    private String name;
    private String imageUrl;
    private LocalDate endDate;
}
