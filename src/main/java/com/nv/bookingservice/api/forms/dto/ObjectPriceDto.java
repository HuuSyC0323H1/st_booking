package com.nv.bookingservice.api.forms.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class ObjectPriceDto {
    private Long id;

    private Long productPackageProgramStageId;

    private Long objectId;

    private String objectName;

    private BigDecimal price;

    private BigDecimal platformFee;

    private Integer quantity;

    private Integer unit;

    private Integer platformUnit;

    private Integer pricingMethod;

    private Integer isEdit;

    private Long productPackageId;

    public ObjectPriceDto() {
    }

    public ObjectPriceDto(Long id, Long productPackageProgramStageId, Long objectId, String objectName, BigDecimal price,
                          BigDecimal platformFee, Integer quantity, Integer unit, Integer platformUnit,
                          Integer pricingMethod, Integer isEdit, Long productPackageId) {
        this.id = id;
        this.productPackageProgramStageId = productPackageProgramStageId;
        this.objectId = objectId;
        this.objectName = objectName;
        this.price = price;
        this.platformFee = platformFee;
        this.quantity = quantity;
        this.unit = unit;
        this.platformUnit = platformUnit;
        this.pricingMethod = pricingMethod;
        this.isEdit = isEdit;
        this.productPackageId = productPackageId;
    }
}
