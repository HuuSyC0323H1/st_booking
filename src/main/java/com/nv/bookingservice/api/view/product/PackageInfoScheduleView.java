package com.nv.bookingservice.api.view.product;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;

@Data
public class PackageInfoScheduleView {

    private Long id;

    private LocalTime hours;

    private String address;

    private String description;

    private List<String> urlImages;
}
