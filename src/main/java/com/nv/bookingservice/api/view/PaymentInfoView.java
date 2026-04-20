package com.nv.bookingservice.api.view;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.nv.bookingservice.api.forms.ticket.CreateBookingForm;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * @author Tieppv
 * @date 11/3/2025 - 4:47 PM
 * Description:
 */
@SuppressWarnings("java:S1068")
@Data
public class PaymentInfoView {
    private CreateBookingForm.Customer customer;

    private BigDecimal totalAmount;

    private Integer paymentStatus;

    private String paymentGateway;

    private String paymentMethod;

    private BigDecimal paymentAmount;

    private Double discountAmount;

    private String paymentTransactionNo;

    private String note;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime paymentDate;

    private Map<String, Object> moreInfo;
}
