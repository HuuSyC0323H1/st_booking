package com.nv.bookingservice.api.forms.order;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class BookingOrderCustomerUpdateForm {

    @NotBlank()
    @Schema(description = "Mã đơn hàng", example = "order123")
    private String id;

    @NotBlank()
    @Schema(description = "Tên ngân hàng", example = "Ngân hàng quân đội MB")
    private String nameBank;

    @NotBlank()
    @Schema(description = "Chi nhánh ngân hàng", example = "chi nhánh cầu diễn")
    private String branchBank;

    @NotBlank()
    @Schema(description = "Số thẻ ngân hàng", example = "order123")
    private String numberBank;

    @NotBlank()
    @Schema(description = "Tên người dùng", example = "HuuSy")
    private String userNameBank;
}
