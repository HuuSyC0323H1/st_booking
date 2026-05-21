package com.nv.bookingservice.api.forms.order;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ExportForm {

    @Schema(description = "Id của đơn hàng", example = "1fg5q5wd", requiredMode = Schema.RequiredMode.REQUIRED)
    private String id;
}
