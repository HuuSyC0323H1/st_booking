package com.nv.bookingservice.model.document;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import org.springframework.data.mongodb.core.mapping.FieldType;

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

    @Field(value = "total_price", targetType = FieldType.DECIMAL128)
    private BigDecimal totalPrice;

    @Field(value = "payment_amount", targetType = FieldType.DECIMAL128)
    private BigDecimal paymentAmount;

    @Field("info_customer")
    private InfoCustomer infoCustomer;

    @Field("transaction_code")
    private String transactionCode;

    @Field("transaction_info")
    private String transactionInfo;

    @Field("name_transaction_info")
    private String nameTransactionInfo;

    @Field("size_transaction_info")
    private String size;

    @Field("status")
    private Integer status;

    @Field("created_at")
    private LocalDateTime createdAt;

    @Field("updated_at")
    private LocalDateTime updatedAt;
}
