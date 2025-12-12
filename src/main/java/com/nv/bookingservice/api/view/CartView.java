package com.nv.bookingservice.api.view;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.nv.bookingservice.model.document.Cart;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @author Tieppv
 * @date 10/29/2025 - 3:45 PM
 * Description:
 */
@SuppressWarnings("java:S1068")
@Data
public class CartView {
    private String id;
    private Long userId;
    private Double totalPrice;

    private List<Cart.Item> items;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;
}
