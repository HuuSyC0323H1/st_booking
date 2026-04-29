package com.nv.bookingservice.api.forms.order;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
public class ExportOrderForm {

    @NotEmpty
    private List<String> ids;
}
