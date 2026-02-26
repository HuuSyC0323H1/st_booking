package com.nv.bookingservice.api.view.product;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.time.LocalDate;

@Data
@JsonInclude(JsonInclude.Include.ALWAYS)
public class UnratedProductView {
    private Long id;
    private String name;
    private String orderCode;
    private String imageUrl;
    private LocalDate endDate;
}
