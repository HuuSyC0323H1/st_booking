package com.nv.bookingservice.api.view.order;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * @author Tieppv
 * @date 6/5/2026 - 11:24 AM
 * Description:
 */
@Data
public class DetailRefundRequestView {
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

    private Map<String, Object> moreInfo;

    private Map<String, Object> orderInfo;
}
