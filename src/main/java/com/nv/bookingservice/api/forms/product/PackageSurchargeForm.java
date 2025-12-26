package com.nv.bookingservice.api.forms.product;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PackageSurchargeForm {
    private Long id;
    private String name;

    List<SurchargeChild> surchargeChild;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SurchargeChild{
        private Long surchargeId;

        private BigDecimal price;
    }
}
