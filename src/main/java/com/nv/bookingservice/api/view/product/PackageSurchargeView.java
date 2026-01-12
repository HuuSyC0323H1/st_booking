package com.nv.bookingservice.api.view.product;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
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
@JsonIgnoreProperties(ignoreUnknown = true)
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
    @JsonIgnoreProperties(ignoreUnknown = true)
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
            if (surcharge != null) {
                return surcharge.getName();
            }
            return surchargeName;
        }

        public String getDescription() {
            if (surcharge != null) {
                return surcharge.getDescription();
            }
            return description;
        }
    }
}
