package com.nv.bookingservice.model.document;

import lombok.Data;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import org.springframework.data.redis.core.index.Indexed;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * @author Tieppv
 * @date 11/1/2025 - 5:55 AM
 * Description:
 */
@SuppressWarnings("java:S1068")
@Data
@Document("payment_logs")
public class PaymentLog {
    @Id
    private String id;

    @Indexed
    @Field(name = "user_id")
    private Long userId;

    @Indexed
    @Field(name = "order_code")
    private String orderCode;

    @Field(name = "status")
    private Integer status;              // trạng thái thanh toán     0: chờ thanh toán       1: đã thanh toán    2: chưa hoàn tiền   3: đã hoàn tiền

    @Field(name = "total_price")
    private BigDecimal totalPrice;

    @Field(name = "orders")
    private List<String> orders;

    @Field(name = "payment_date")
    private LocalDateTime paymentDate;

    @Field(name = "transaction_no")
    private String transactionNo;

    @CreatedDate
    @Field(name = "created_at")
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Field(name = "updated_at")
    private LocalDateTime updatedAt;
}
