package com.nv.bookingservice.api.forms.product;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.ALWAYS)
@JsonIgnoreProperties(ignoreUnknown = true)
public class CustomerPriceForm {
    private Long id;

    private Long objectId;

    private Integer quantity;

    private Integer type;

    private Integer unit;

    private Integer platformUnit;

    private Integer pricingMethod;

    private BigDecimal platformFee;

    private BigDecimal price;
}
