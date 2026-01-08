package com.nv.bookingservice.api.forms.product;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class SurchargeCreateForm {
    @NotBlank
    private String name;
    @NotBlank
    private String description;
}
