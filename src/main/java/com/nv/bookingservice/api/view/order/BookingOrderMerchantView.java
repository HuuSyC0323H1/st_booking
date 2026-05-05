package com.nv.bookingservice.api.view.order;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class BookingOrderMerchantView {

    private String id;

    private String code;

    private List<BookingOrderItemView> bookingOrderViews;

    private Double totalPrice;

    private Double totalPriceMerchant;

    private InfoMerchantBankView infoMerchantBank;

    private String nameMerchant;

    private String transactionCode;

    private String transactionInfo;

    private String nameTransactionInfo;

    private Integer status;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
