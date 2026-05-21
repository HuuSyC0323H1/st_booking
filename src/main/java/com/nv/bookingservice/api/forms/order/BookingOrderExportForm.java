package com.nv.bookingservice.api.forms.order;

import io.swagger.v3.oas.annotations.media.Schema;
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
    @Schema(description = "Hình thức xuất theo (lựa chọn hoặc lọc)", example = "SELECT | FILTER", requiredMode = Schema.RequiredMode.REQUIRED)
    private String mode;

    @Schema(description = "Danh sách đơn hàng muốn xuất", example = "[r4w2gw, 22dsa32]")
    private List<String> selectedId;

    @Schema(description = "Dành cho mode = FILTER")
    private BookingOrderFilterForm filters;
}
