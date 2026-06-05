package com.nv.bookingservice.api.forms.order;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
public class ExportOrderForm {

    @NotEmpty
    @Schema(description = "Id của đơn hàng", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<String> ids;
}
