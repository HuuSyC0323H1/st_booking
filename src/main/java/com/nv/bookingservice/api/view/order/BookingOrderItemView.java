package com.nv.bookingservice.api.view.order;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class BookingOrderItemView {

    private String id;

    private String orderCode;

    private String userName;

    private String createOrder;

    private String productType;

    private String nameMerchant;

    private BigDecimal totalPrice;

    private String productCode;

    private String productName;

    private Integer quantity;
}
