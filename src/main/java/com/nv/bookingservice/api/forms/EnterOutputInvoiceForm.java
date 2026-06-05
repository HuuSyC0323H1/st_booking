package com.nv.bookingservice.api.forms;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;


@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class EnterOutputInvoiceForm {
    @NotBlank (message = "id không được để trống")
    private String id;

    @NotBlank(message = "NUMBER_REQUIRED")
    @Pattern(regexp = "^\\s*\\S+\\s*$", message = "MUST_NOT_CONTAIN_WHITE_SPACES")
    @Pattern(regexp = "^\\s*[0-9]{8}\\s*$", message = "NUMBER_MAX_LENGTH_8")
    @Pattern(regexp = "^\\s*(?!0+$)[0-9]+\\s*$", message = "DO_NOT_ALLOWS_ALL_ZEROS")
    @Pattern(regexp = "^\\s*[0-9]+\\s*$", message = "ONLY_ALLOW_NUMBERS_FROM_0_TO_9")
    private String number;

    private String file;

    private String size;
}
