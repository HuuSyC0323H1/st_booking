package com.nv.bookingservice.api.forms.order;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class BookingOrderCustomerConfirmForm {

    @NotBlank()
    @Schema(description = "ID yêu cầu")
    private String id;

    @NotBlank()
    @Schema(description = "Mã giao dịch", example = "order123")
    private String transactionCode;

    @Schema(description = "Thông tin giao dịch", example = "chuyển khoản hoàn tiền")
    @NotBlank()
    private String transactionInfo;
}
