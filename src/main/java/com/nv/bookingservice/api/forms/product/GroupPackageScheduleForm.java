package com.nv.bookingservice.api.forms.product;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class GroupPackageScheduleForm {
    private Long id;

    private Integer stt;

    private String name;

    @Builder.Default
    private List<PackageInfoScheduleForm> packageInfoScheduleForms = List.of();
}
