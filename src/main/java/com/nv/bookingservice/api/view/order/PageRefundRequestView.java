package com.nv.bookingservice.api.view.order;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author Tieppv
 * @date 6/4/2026 - 3:38 PM
 * Description:
 */
@Data
public class PageRefundRequestView {
    private String id;

    private String requestCode;

    private String orderCode;

    private Double orderAmount;

    private String refundBankName;

    private String refundBankBranch;

    private String refundBankAccountNumber;

    private String refundBankAccountName;

    private Double refundAmount;

    private LocalDateTime createdAt;

    private String transactionCode;

    private String transactionInfo;

    private Integer status;

    private LocalDateTime updatedAt;
}
