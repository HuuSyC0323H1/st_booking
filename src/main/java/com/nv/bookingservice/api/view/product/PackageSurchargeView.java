package com.nv.bookingservice.api.view.product;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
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
@JsonInclude(JsonInclude.Include.ALWAYS)
public class PackageSurchargeView {

    private Long id;

    @JsonIgnore
    private Surcharge surcharge;

    private String name;

    @JsonProperty("surchargeChild")
    List<SurchargeChildView> surchargeChild;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SurchargeChildView {
        private Long id;
        @JsonIgnore
        private Surcharge surcharge;
        @JsonProperty("surchargeId")
        private Long surchargeId;
        private String surchargeName;
        @JsonProperty("price")
        private BigDecimal price;
        private String description;

        public String getName() {
            return surcharge.getName();
        }

        public String getDescription() {
            return surcharge.getDescription();
        }
    }
}
