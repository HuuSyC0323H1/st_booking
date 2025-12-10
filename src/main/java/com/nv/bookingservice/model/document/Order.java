package com.nv.bookingservice.model.document;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.nv.bookingservice.infrastructure.config.InstantToEpochMillisSerializer;
import lombok.Data;
import lombok.experimental.Accessors;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import org.springframework.data.mongodb.core.mapping.MongoId;
import org.springframework.data.redis.core.index.Indexed;

import java.time.Instant;
import java.util.Map;

/**
 * @author Tieppv
 * @date 5/30/2025 - 9:42 AM
 * Description:
 */
@Document("orders")
@Data
@Accessors(chain = true)
public class Order {
    @MongoId
    private String id;

    @Field("order_id")
    @Indexed
    private String orderId;

    @Field("name")
    private String name;

    @Field("code")
    @Indexed
    private String code;

    @Field("type")
    private String type;

    @Field("order_info")
    private String orderInfo;

    @Field("status")
    private Integer status;

    @Field("user_id")
    @Indexed
    private Long userId;

    @Field("amount")
    private Long amount;

    @Field("discount")
    private Long discount;

    @Field("customer")
    private Customer customer;

    @JsonSerialize(using = InstantToEpochMillisSerializer.class)
    @Field("created_date")
    private Instant createdDate;

    @JsonSerialize(using = InstantToEpochMillisSerializer.class)
    @Field("expire_date")
    private Instant expireDate;

    @Field("shipping_costs")
    private Long shippingCosts;

    @Field("detail")
    private Map<String, Object> detail;
}
