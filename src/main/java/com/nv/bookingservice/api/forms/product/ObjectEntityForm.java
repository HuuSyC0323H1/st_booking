package com.nv.bookingservice.api.forms.product;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ObjectEntityForm {
    @NotBlank
    private String name;
    private String code;
    @NotBlank
    private String description;
}
