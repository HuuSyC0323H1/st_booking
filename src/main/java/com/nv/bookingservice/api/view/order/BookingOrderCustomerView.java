package com.nv.bookingservice.api.view.order;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.nv.bookingservice.api.view.PageResponse;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class BookingOrderCustomerView<T> {

    private String id;

    private String code;

    private String orderCode;

    private Double totalPrice;

    private Double paymentAmount;

    private InfoCustomerView infoCustomer;

    private String transactionCode;

    private String transactionInfo;

    private String size;

    private String nameTransactionInfo;

    private Integer status;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    private PageResponse<T> bookingOrderViews;
}
