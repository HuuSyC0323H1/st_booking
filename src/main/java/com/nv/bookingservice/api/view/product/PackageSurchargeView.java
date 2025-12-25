package com.nv.bookingservice.api.view.product;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.nv.bookingservice.model.product.Surcharge;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PackageSurchargeView {

    @JsonIgnore
    private Surcharge surcharge;

    private String name;

    List<SurchargeChildView> surchargeChildViews;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SurchargeChildView {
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
