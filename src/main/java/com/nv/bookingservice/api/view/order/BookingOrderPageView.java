package com.nv.bookingservice.api.view.order;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class BookingOrderPageView {

    private String id;

    private String orderCode;

    private String peopleOrder;

    private String productType;

    private List<String> packageName;

    private String channel;

    private String provinceName;

    private String nameMerchant;

    private BigDecimal totalPrice;

    private String orderStatus;

    private Integer paymentStatus;

    private String paymentTime;

    private String userName;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    private String checkInDate;


}
