package com.nv.bookingservice.api.view.order;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.domain.Page;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class BookingOrderCustomerView {

    private String id;

    private String code;

    private String orderCode;

    private Double totalPrice;

    private Double paymentAmount;

    private InfoCustomerView infoCustomer;

    private String transactionCode;

    private String transactionInfo;

    private String nameTransactionInfo;

    private Integer status;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    private Page<BookingOrderItemView> bookingOrderViews;
}
