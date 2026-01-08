package com.nv.bookingservice.api.forms.product;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ObjectEntityForm {
    private String name;
    private String code;
    private String description;
}
