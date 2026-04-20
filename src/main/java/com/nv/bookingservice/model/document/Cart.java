package com.nv.bookingservice.model.document;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.annotation.Transient;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import org.springframework.data.redis.core.index.Indexed;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * @author Tieppv
 * @date 10/29/2025 - 11:23 AM
 * Description:
 */
@SuppressWarnings("java:S1068")
@Data
@Document("carts")
public class Cart {
    @Id
    private String id;

    @Indexed
    @Field(name = "user_id")
    private Long userId;

    @Field(name = "status")
    private String status;          // ACTIVE: hoạt động thường xuyên      // ABANDONED: lâu chưa hoạt động

    @Field(name = "total_price")
    private Double totalPrice;

    @Field(name = "items")
    private List<Item> items;

    @CreatedDate
    @Field(name = "created_at")
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Field(name = "updated_at")
    private LocalDateTime updatedAt;

    @Getter
    @Setter
    public static class Item {
        @Field(name = "type")
        private String type;          // loại dịch vụ

        @Field(name = "item_id")
        private String itemId;

        @Field(name = "title")
        private String title;

        @Field(name = "quantity")
        private Integer quantity;

        @Field(name = "price")
        private BigDecimal price;

        @Field(name = "expired")
        private Boolean expired = false;

        @Field(name = "more_info")
        private Map<String, Object> moreInfo;

        @Field(name = "coupons")
        private List<Coupon> coupons;

        @Transient
        private String image;

        @Transient
        private String note;

        @Field(name = "updated_at")
        private LocalDateTime updatedAt;
    }

    @Getter
    @Setter
    public static final class Coupon {
        private String giftCode;
        private Double discountAmount;
    }
}
