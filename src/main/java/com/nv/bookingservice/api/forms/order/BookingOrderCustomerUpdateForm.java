package com.nv.bookingservice.api.forms.order;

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
public class BookingOrderCustomerUpdateForm {

    @NotBlank()
    @Schema(description = "Mã yêu cầu hoàn tiền cho khách hàng", example = "order123")
    private String id;

    @NotBlank(message = "NAME_BANK_REQUIRED")
    @Schema(description = "Tên ngân hàng", example = "Ngân hàng quân đội MB")
    private String nameBank;

    @NotBlank(message = "BRANCH_BANK_REQUIRED")
    @Schema(description = "Chi nhánh ngân hàng", example = "chi nhánh cầu diễn")
    private String branchBank;

    @NotBlank(message = "NUMBER_BANK_REQUIRED")
    @Schema(description = "Số thẻ ngân hàng", example = "order123")
    @Size(max = 50, message = "NUMBER_BANK_MAX_LENGTH_9")                          // tối đa 9 ký tự
    @Pattern(regexp = "^[a-zA-Z0-9]+$", message = "NUMBER_BANK_INVALID_FORMAT")    // chỉ chứa chữ cái và số
    private String numberBank;

    @NotBlank(message = "USER_NAME_BANK_REQUIRED")
    @Size(max = 100, message = "USER_NAME_BANK_MAX_LENGTH_100")
    @Schema(description = "Tên người dùng", example = "HuuSy")
    private String userNameBank;
}
