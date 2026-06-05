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
    @Schema(description = "ID yêu cầu hoàn tiền cho khách hàng")
    private String id;

    @NotBlank(message = "BANK_NAME_REQUIRED")
    @Schema(description = "Tên ngân hàng", example = "Ngân hàng quân đội MB")
    private String bankName;

    @NotBlank(message = "BANK_BRANCH_REQUIRED")
    @Schema(description = "Chi nhánh ngân hàng", example = "chi nhánh cầu diễn")
    private String bankBranch;

    @NotBlank(message = "ACCOUNT_NUMBER_REQUIRED")
    @Schema(description = "Số tài khoản", example = "66668888")
    private String accountNumber;

    @NotBlank(message = "ACCOUNT_NAME_REQUIRED")
    @Size(max = 100, message = "ACCOUNT_NAME_MAX_LENGTH_100")
    @Schema(description = "Tên chủ tài khoản", example = "HuuSy")
    private String accountName;
}
