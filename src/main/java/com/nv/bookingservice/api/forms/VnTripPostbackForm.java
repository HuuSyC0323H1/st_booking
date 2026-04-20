package com.nv.bookingservice.api.forms;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * @author Tieppv
 * @date 10/9/2025 - 10:39 AM
 * Description:
 */
@SuppressWarnings("java:S1068")
@Getter
@Setter
public class VnTripPostbackForm implements Serializable {
    @NotBlank(message = "Token is required")
    private String token;

    @JsonProperty("order_code")
    @NotBlank(message = "Order code is required")
    private String orderCode;

    @JsonProperty("order_type")
    @NotBlank(message = "Order type is required")
    private String orderType;

    @JsonProperty("order_status")
    @NotBlank(message = "Order status is required")
    private String orderStatus;

    @JsonProperty("request_time")
    @NotNull(message = "Request time is required")
    private String requestTime;

    @JsonProperty("total_price")
    @NotNull(message = "Total price is required")
    private BigDecimal totalPrice;

    @Valid
    @NotNull(message = "Items is required")
    @JsonProperty("items")
    private List<OrderItem> items;

    @Getter
    @Setter
    public static class OrderItem {

        @JsonProperty("id")
        @NotBlank(message = "ID product is required")
        private String id;

        @JsonProperty("product_code")
        @NotBlank(message = "Product code is required")
        private String productCode;

        @JsonProperty("product_name")
        @NotBlank(message = "Product name is required")
        private String productName;

        @JsonProperty("quantity")
        @NotNull(message = "Quantity is required")
        private Integer quantity;
    }

    @JsonProperty("email")
    @NotNull(message = "Email price is required")
    private String email;

    @JsonProperty("phone")
    @NotNull(message = "Phone is required")
    private String phone;

    @JsonProperty("first_name")
    @NotNull(message = "First name is required")
    private String firstName;

    @JsonProperty("last_name")
    @NotNull(message = "Last name is required")
    private String lastName;
}
