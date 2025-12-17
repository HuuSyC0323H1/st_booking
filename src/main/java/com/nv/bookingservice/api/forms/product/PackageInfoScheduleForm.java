package com.nv.bookingservice.api.forms.product;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PackageInfoScheduleForm {

    @JsonFormat(pattern = "HH:mm")
    private LocalTime hours;

    private String address;

    private String description;

    private List<String> urlImages;
}
