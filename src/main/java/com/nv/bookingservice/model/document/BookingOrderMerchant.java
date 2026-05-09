package com.nv.bookingservice.model.document;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import org.springframework.data.mongodb.core.mapping.FieldType;
import org.springframework.data.redis.core.index.Indexed;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Document("booking_orders_merchant")
public class BookingOrderMerchant {

    @Id
    private String id;

    @Field("code")
    private String code;

    @Indexed
    @Field("order_code")
    private List<String> orderCode;

    @Field("partner_code")
    private String partnerCode;

    @Field("transaction_code")
    private String transactionCode;

    @Field("transaction_info")
    private String transactionInfo;

    @Field("name_transaction_info")
    private String nameTransactionInfo;

    @Field(value = "total_price", targetType = FieldType.DECIMAL128)
    private BigDecimal totalPrice;

    @Field(value = "total_price_merchant", targetType = FieldType.DECIMAL128)
    private BigDecimal totalPriceMerchant;

    @Field(value = "total_price_user", targetType = FieldType.DECIMAL128)
    private BigDecimal totalPriceUser;

    @Field("status")
    private Integer status;

    @CreatedDate
    @Field(name = "created_at")
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Field(name = "updated_at")
    private LocalDateTime updatedAt;

    @Field (value = "time_update_status")
    private LocalDateTime timeUpdateStatus;
}
