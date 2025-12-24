package com.nv.bookingservice.api.view.product;

import lombok.Data;

import java.util.List;

@Data
public class PackageScheduleView {

    private Long id;

    private Integer stt;

    private String name;

    private List<PackageInfoScheduleView> packageInfoScheduleForms;
}
