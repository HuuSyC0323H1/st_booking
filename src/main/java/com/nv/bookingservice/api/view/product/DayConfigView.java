package com.nv.bookingservice.api.view.product;

import lombok.Data;

import java.util.List;

@Data
public class DayConfigView {
    List<String> dayRunExcludeDates;
    List<String> dayConfigExcludeDates;
}
