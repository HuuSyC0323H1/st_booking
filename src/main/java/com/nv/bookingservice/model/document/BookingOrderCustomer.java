package com.nv.bookingservice.model.document;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Document("booking_orders_customer")
public class BookingOrderCustomer {

    @Id
    private String id;

    @Field("code")
    private String code;

    @Field("order_code")
    private String orderCode;

    @Field("total_price")
    private BigDecimal totalPrice;

    @Field("payment_amount")
    private BigDecimal paymentAmount;

    @Field("info_customer")
    private InfoCustomer infoCustomer;

    @Field("transaction_code")
    private String transactionCode;

    @Field("transaction_info")
    private String transactionInfo;

    @Field("name_transaction_info")
    private String nameTransactionInfo;

    @Field("status")
    private Integer status;

    @Field("created_at")
    private LocalDateTime createdAt;

    @Field("updated_at")
    private LocalDateTime updatedAt;
}
