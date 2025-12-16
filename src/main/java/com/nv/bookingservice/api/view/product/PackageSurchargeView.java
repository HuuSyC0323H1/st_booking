package com.nv.bookingservice.api.view.product;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.nv.bookingservice.model.product.Surcharge;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class PackageSurchargeView {

    private Long id;

    private Long surchargeId;

    @JsonIgnore
    private Surcharge surcharge;

    private String name;

    private String description;

    private BigDecimal price;

    public String getName() {
        return surcharge.getName();
    }

    public String getDescription() {
        return surcharge.getDescription();
    }
}
