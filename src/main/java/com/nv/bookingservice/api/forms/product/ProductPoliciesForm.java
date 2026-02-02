package com.nv.bookingservice.api.forms.product;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.nv.bookingservice.infrastructure.constants.CancelUnit;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class ProductPoliciesForm {
    private Long id;

    private Long productTypePolicyId;

    private String name;

    private String value;

    private CancelUnit cancelUnit;

    private Integer cancelDuration;
}
