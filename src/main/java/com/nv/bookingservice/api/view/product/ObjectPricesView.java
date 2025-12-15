package com.nv.bookingservice.api.view.product;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.nv.bookingservice.model.product.ObjectEntity;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class ObjectPricesView {

    private Long id;

    private Long objectId;

    private String objectName;

    private String objectCode;

    private String objectDescription;

    private BigDecimal price;

    private Integer quantity;

    private Integer unit;

    private Integer pricingMethod;

    @JsonIgnore
    private ObjectEntity objectEntity;

    @JsonProperty
    public String getObjectName() {
        return objectEntity.getName();
    }

    @JsonProperty
    public String getObjectCode() {
        return objectEntity.getCode();
    }

    @JsonProperty
    public String getObjectDescription() {
        return objectEntity.getDescription();
    }
}
