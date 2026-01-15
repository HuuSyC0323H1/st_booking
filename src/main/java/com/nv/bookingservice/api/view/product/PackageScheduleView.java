package com.nv.bookingservice.api.view.product;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.util.List;

@Data
@JsonInclude(JsonInclude.Include.ALWAYS)
public class PackageScheduleView {

    private Long id;

    private Integer stt;

    private String name;

    private List<PackageInfoScheduleView> packageInfoScheduleForms;
}
