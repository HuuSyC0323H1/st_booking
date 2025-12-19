package com.nv.bookingservice.api.forms.product;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class ProgramAdminApproveForm {
    private Integer id;
    private List<PlatFormFeeForm> objectPrices;

    @Data
    public static class PlatFormFeeForm{
        private Long id;
        private BigDecimal platformFee;
    }
}
