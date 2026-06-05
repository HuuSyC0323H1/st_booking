package com.nv.bookingservice.model.document;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import java.time.LocalDateTime;

@Data
@Document("invoice")
public class Invoice {
    @Id
    private String id;

    @Field("order_code")
    private String orderCode;

    @Field("input_invoice_number")
    private String inputInvoiceNumber;


    @Field("output_invoice_number")
    private String outputInvoiceNumber;

    @Field("output_invoice_file")
    private String outputInvoiceFile;

    @Field("size_output_invoice_file")
    private String size;

    @Field("invoice_status")
    private Integer invoiceStatus;               //1 đã xuất hoá đơn , 0: chưa xuất hoá đơn

    @Field(name = "created_at")
    private LocalDateTime createdAt;

    @Field(name = "updated_at")
    private LocalDateTime updatedAt;

}
