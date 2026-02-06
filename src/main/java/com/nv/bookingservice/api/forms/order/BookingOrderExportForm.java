package com.nv.bookingservice.api.forms.order;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class BookingOrderExportForm {

    @NotBlank()
    private String mode;

    private List<String> selectedId;

    private BookingOrderFilterForm filters;
}
