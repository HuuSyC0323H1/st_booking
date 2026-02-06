package com.nv.bookingservice.model.document;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import org.springframework.data.redis.core.index.Indexed;

import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Document("booking_orders_invoice")
public class BookingOrderInvoice {

    @Id
    private String id;

    @Indexed
    @Field("order_code")
    private String orderCode;

    @Field("partner_code")
    private String partnerCode;

    @Field("info_order")
    private List<String> infoOrder;

    @Field("input_invoice")
    private String inputInvoice;

    @Field("output_invoice")
    private String outPutInvoice;

    @Field("file_output_invoice")
    private List<String> fileOutputInvoice;

    @Field("total_price")
    private Double totalPrice;

    @Field("status")
    private String status;

    @CreatedDate
    @Field(name = "created_at")
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Field(name = "updated_at")
    private LocalDateTime updatedAt;
}
