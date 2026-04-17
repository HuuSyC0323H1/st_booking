package com.nv.bookingservice.api.view;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.nv.bookingservice.model.document.FileBookingOrder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * @author Tieppv
 * @date 10/30/2025 - 3:29 PM
 * Description:
 */
@SuppressWarnings("java:S1068")
@Data
public class OrderView {
    private String id;
    private Long userId;
    private String orderName;
    private String orderCode;
    private String orderType;
    private String orderStatus;
    private Double totalPrice;
    private String paymentMethod;
    private String paymentGateway;
    private Double paymentAmount;
    private Double discountAmount;
    private String paymentTransactionNo;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime paymentDate;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime paymentDeadline;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime cancelAvailableAt;

    private Map<String, Object> moreInfo;

    private List<String> files;
}
