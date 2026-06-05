package com.nv.bookingservice.api.forms.order;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.nv.bookingservice.infrastructure.constants.Message;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
@Schema(
        name = "ConfirmBookingOrderForm",
        description = "Form dữ liệu bắt buộc gửi lên từ phía Client để thực hiện thao tác xác nhận đơn đặt dịch vụ (Booking Order). " +
                "Chứa ID đơn hàng và thông tin số hóa đơn đầu ra đi kèm."
)
public class ConfirmBookingOrderForm {

    @NotBlank(message = Message.NOT_EMPTY)
    @Schema(description = "Id của đơn hàng", example = "Rf486sD2AS", requiredMode = Schema.RequiredMode.REQUIRED)
    private String id;

    @Schema(description = "Danh sách file vé của đơn hàng", example = "[data_files/file_hoadon_Rf486sD2AS.zip]")
    private List<FileBookingOrderForm> files;

    @Schema(description = "Số hóa đơn", example = "123465")
    private String invoiceNumber;

    @Schema(description = "Uuid của nhân viên phụ trách đơn hàng", example = "rd256")
    private String uuidAccountStaff;
}
