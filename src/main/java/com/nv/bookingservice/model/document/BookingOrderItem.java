package com.nv.bookingservice.model.document;

import lombok.Data;
import org.springframework.data.mongodb.core.mapping.Field;

/**
 * @author Tieppv
 * @date 10/9/2025 - 10:21 AM
 * Description:
 */
@Data
@SuppressWarnings("java:S1068")
public class BookingOrderItem {
    @Field("id")
    private String id;

    @Field("product_code")
    private String productCode;

    @Field("product_name")
    private String productName;

    @Field("quantity")
    private Integer quantity;
}
