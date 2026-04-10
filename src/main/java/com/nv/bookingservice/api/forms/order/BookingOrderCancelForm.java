package com.nv.bookingservice.api.forms.order;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class BookingOrderCancelForm {

    @NotBlank()
    @Schema(description = "Id của đơn hàng", example = "Rf486sD2AS")
    private String id;

    @NotBlank()
    @Schema(description = "Lý do hủy đơn", example = "Không đủ thông tin do nhà bán chưa được thanh toán")
    private String reasonCancel;
}
