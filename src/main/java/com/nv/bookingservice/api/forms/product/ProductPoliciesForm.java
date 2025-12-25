package com.nv.bookingservice.api.forms.product;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductPoliciesForm {
    private Long id;

    private Long productTypePolicyId;

    private String name;

    private String value;
}
