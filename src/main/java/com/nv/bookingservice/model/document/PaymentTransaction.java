package com.nv.bookingservice.model.document;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import org.springframework.data.redis.core.index.Indexed;

import java.time.LocalDateTime;

@SuppressWarnings("java:S1068")
@Data
@Document("payment_transaction")
public class PaymentTransaction {
    @Id
    private String id;

    @Indexed
    @Field(name = "user_id")
    private Long userId;

    @Indexed
    @Field(name = "order_code")
    private String orderCode;

    @Field(name = "order_create")
    private Long orderCreate;

    @Field(name = "order_type")
    private String orderType;
}
