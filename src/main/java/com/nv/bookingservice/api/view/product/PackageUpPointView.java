package com.nv.bookingservice.api.view.product;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalTime;

@Data
public class PackageUpPointView {

    private Long id;

    private LocalTime checkInTime;

    private String address;

    private Integer city;

    private Integer ward;

    private BigDecimal latitude;

    private BigDecimal longitude;

    private String pickupMethod;
}
