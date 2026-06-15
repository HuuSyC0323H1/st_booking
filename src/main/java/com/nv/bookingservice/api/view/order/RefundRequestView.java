package com.nv.bookingservice.api.view.order;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author Tieppv
 * @date 5/12/2026 - 9:55 AM
 * Description:
 */
@Data
public class RefundRequestView {
    private String id;
    private String orderCode;
    private Double refundAmount;
    private LocalDateTime createdAt;
}
