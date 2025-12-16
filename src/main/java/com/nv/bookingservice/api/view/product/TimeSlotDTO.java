package com.nv.bookingservice.api.view.product;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Data
public class TimeSlotDTO {

    private Long id;

    private LocalDate startDate;

    private LocalDate endDate;

    @JsonIgnore
    private String hour;

    private List<LocalTime> hours;

    public List<LocalTime> getHours() {
        if (hour == null || hour.isBlank()) {
            return List.of();
        }

        if (hour.contains("-")) {
            String[] parts = hour.split("-");
            LocalTime start = LocalTime.parse(parts[0].trim());
            LocalTime end = LocalTime.parse(parts[1].trim());

            List<LocalTime> result = new ArrayList<>();
            LocalTime current = start;

            while (!current.isAfter(end)) {
                result.add(current);
                current = current.plusHours(1);
            }
            return result;
        }

        if (hour.contains(",")) {
            return Arrays.stream(hour.split(","))
                    .map(String::trim)
                    .map(LocalTime::parse)
                    .toList();
        }

        return List.of(LocalTime.parse(hour.trim()));
    }
}
