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

    @JsonIgnore
    private String urlImages;

    private List<String> images;

    public List<String> getImages() {
        return Arrays.asList(urlImages.split(","));
    }
}
