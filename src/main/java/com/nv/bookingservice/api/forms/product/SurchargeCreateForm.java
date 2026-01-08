package com.nv.bookingservice.api.forms.product;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class SurchargeCreateForm {
    private String name;
    private String description;
}
