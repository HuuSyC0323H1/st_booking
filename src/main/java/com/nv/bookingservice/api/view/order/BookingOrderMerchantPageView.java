package com.nv.bookingservice.api.view.order;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class BookingOrderMerchantPageView {

    private String id;

    private String code;

    private BigDecimal totalPrice;

    private BigDecimal totalPriceMerchant;

    private BigDecimal totalPriceUser;

    private InfoMerchantBankView infoMerchantBank;

    private String nameMerchant;

    private String transactionCode;

    private String transactionInfo;

    private String nameTransactionInfo;

    private Integer status;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
