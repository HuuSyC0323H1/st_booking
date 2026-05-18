package com.nv.bookingservice.api.view.order;

import com.nv.bookingservice.api.view.PageResponse;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class BookingOrderMerchantView<T> {

    private String id;

    private String code;

    private PageResponse<T> bookingOrderViews;

    private Double totalPrice;

    private Double totalPriceMerchant;

    private InfoMerchantBankView infoMerchantBank;

    private String nameMerchant;

    private String transactionCode;

    private String sizeTransactionInfo;

    private String transactionInfo;

    private String nameTransactionInfo;

    private Integer status;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
