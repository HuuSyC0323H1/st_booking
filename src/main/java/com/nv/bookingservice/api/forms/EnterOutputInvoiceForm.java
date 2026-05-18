package com.nv.bookingservice.api.forms;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;


@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class EnterOutputInvoiceForm {
    @NotBlank (message = "id không được để trống")
    private String id;

    private String number;

    private String file;

    private String size;
}
