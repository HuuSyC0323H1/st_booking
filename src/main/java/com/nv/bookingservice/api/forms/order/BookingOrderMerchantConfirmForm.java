package com.nv.bookingservice.api.forms.order;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class BookingOrderMerchantConfirmForm {

    @NotBlank()
    @Schema(description = "Mã đơn hàng", example = "order123")
    private String id;

    @NotBlank(message = "TRANSACTION_CODE_REQUIRED")                                  // không được để trống
    @Size(max = 50, message = "TRANSACTION_CODE_MAX_LENGTH_50")                          // tối đa 50 ký tự
    @Pattern(regexp = "^[a-zA-Z0-9]+$", message = "TRANSACTION_CODE_INVALID_FORMAT")  // chỉ chứa chữ cái và số
    @Schema(description = "Mã giao dịch", example = "order123")
    private String transactionCode;

    @Schema(description = "Ảnh thông tin giao dịch", example = "https:://cdn-dev.sentrip.vn/tmp/data_files/file/image.jpg")
    private String transactionInfo;

    @Schema(description = "Tên giao dịch", example = "abcx")
    private String nameTransactionInfo;

    @Schema(description = "Kích thước file", example = "1024")
    private String size;
}
