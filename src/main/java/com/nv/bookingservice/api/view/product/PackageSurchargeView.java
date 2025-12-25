package com.nv.bookingservice.api.view.product;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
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

    @JsonProperty("surchargeChild")
    List<SurchargeChildView> surchargeChild;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SurchargeChildView {
        @JsonIgnore
        private Surcharge surcharge;
        @JsonProperty("surchargeId")
        private Long id;
        private String surchargeName;
        @JsonProperty("price")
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
