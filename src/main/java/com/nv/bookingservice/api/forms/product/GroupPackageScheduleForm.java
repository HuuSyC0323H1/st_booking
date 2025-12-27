package com.nv.bookingservice.api.forms.product;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GroupPackageScheduleForm {
    private Long id;

    private Integer stt;

    private String name;

    private List<PackageInfoScheduleForm> packageInfoScheduleForms;
}
