package com.nv.bookingservice.api.forms.order;

import com.nv.bookingservice.infrastructure.constants.Message;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ConfirmBookingOrderForm {

    @NotBlank(message = Message.NOT_EMPTY)
    private String id;

    private List<FileBookingOrderForm> files;

    private String invoiceNumber;

    private String uuidAccountStaff;
}
