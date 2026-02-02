package com.nv.bookingservice.api.view.product;

import com.nv.bookingservice.infrastructure.constants.CancelUnit;
import lombok.Data;

@Data
public class ProductPoliciesView {

    private Long id;

    private Long productTypePolicyId;

    private String name;

    private CancelUnit cancelUnit;

    private Integer cancelDuration;

    private String value;
}
