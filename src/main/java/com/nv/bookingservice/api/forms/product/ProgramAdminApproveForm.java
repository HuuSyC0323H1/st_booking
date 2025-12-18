package com.nv.bookingservice.api.forms.product;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class ProgramAdminApproveForm {
    private Integer id;
    private PlatFormFeeForm objectPrices;

    @Data
    public static class PlatFormFeeForm{
        private Integer id;
        private BigDecimal platformFee;
    }
}
