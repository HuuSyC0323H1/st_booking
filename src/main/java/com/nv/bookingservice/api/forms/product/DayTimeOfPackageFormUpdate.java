package com.nv.bookingservice.api.forms.product;

import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class DayTimeOfPackageFormUpdate {
    private Long id;

    private LocalDate startDate;

    private LocalDate endDate;

    private List<String> hours;
}
