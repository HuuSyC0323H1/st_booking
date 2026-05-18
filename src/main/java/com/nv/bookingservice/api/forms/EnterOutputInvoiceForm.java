package com.nv.bookingservice.api.forms;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;


@Data
public class EnterOutputInvoiceForm {
    @NotBlank (message = "id không được để trống")
    private String id;

    private String number;

    private String file;
}
