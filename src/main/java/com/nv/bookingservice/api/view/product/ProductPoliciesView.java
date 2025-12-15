package com.nv.bookingservice.api.view.product;

import lombok.Data;

@Data
public class ProductPoliciesView {

    private Long id;

    private Long productTypePolicyId;

    private String name;

    private String value;
}
