package com.nv.bookingservice.api.view.product;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.nv.bookingservice.model.product.Surcharge;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class PackageSurchargeView {

    @JsonIgnore
    private Surcharge surcharge;

    private String name;

    List<SurchargeChildView> surchargeChildViews;

    @Data
    public class SurchargeChildView {
        @JsonIgnore
        private Surcharge surcharge;
        private Long id;
        private String surchargeName;
        private BigDecimal price;
        private String description;

        public String getSurchargeName() {
            return surcharge.getName();
        }

        public String getDescription() {
            return surcharge.getDescription();
        }
    }
}
