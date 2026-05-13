package com.nv.bookingservice.model.document;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import org.springframework.data.mongodb.core.mapping.FieldType;
import org.springframework.data.redis.core.index.Indexed;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * @author Tieppv
 * @date 10/9/2025 - 10:10 AM
 * Description:
 */
@SuppressWarnings("java:S1068")
@Data
@Document("booking_orders")
@CompoundIndex(name = "status_deadline_idx", def = "{'status': 1, 'paymentDeadline': 1}")
public class BookingOrder {
    @Id
    private String id;

    @Field("order_name")
    private String orderName;

    @Indexed
    @Field("user_id")
    private Long userId;

    @Indexed
    @Field("order_code")
    private String orderCode;

    @Indexed
    @Field("order_type")
    private String orderType;

    @Indexed
    @Field("order_status")
    private String orderStatus;         // trạng thái đơn hàng   0: chờ xác nhận     1: đã xác nhận     2: đã hủy
    //                       3: chưa xuất hóa đơn      4: đã xuất hóa đơn
    @Indexed
    @Field("service_status")
    private Integer serviceStatus;       // trạng thái dịch vụ    Loại Vé + Spa:    0: chờ xuất vé       1: đã xuất vé      2: hoàn thành
                                        //                       Loại Tour:        0: chờ xuất hành     1: đang khởi hành  2: hoàn thành
    @Indexed
    @Field("payment_status")
    private Integer paymentStatus;

    @Field("invoice_number")
    private String invoiceNumber;

    @Field("export_invoice_date")
    private LocalDateTime exportInvoiceDate;

    @Field("booking_order")
    private String bookingOrder;

    @Indexed
    @Field("request_time")
    private String requestTime;

    @Field(value = "total_price", targetType = FieldType.DECIMAL128)
    private BigDecimal totalPrice;

    @Field("partner_code")
    private String partnerCode;

    @Field("uuid_account_staff")
    private String uuidAccountStaff;

    @Field("files")
    private List<FileBookingOrder> files;

    @Field("attach_file_urls")
    private List<String> attachFileUrls;

    @Field("partner_order_code")
    private String partnerOrderCode;

    @Field("items")
    private List<BookingOrderItem> items;

    @Field("more_info")
    private Map<String, Object> moreInfo;

    @Field("channel")
    private String channel;

    @Field("payment_method")
    private String paymentMethod;

    @Field("payment_gateway")
    private String paymentGateway;

    @Field(value = "payment_amount", targetType = FieldType.DECIMAL128)
    private BigDecimal paymentAmount;

    @Field(name = "payment_date")
    private LocalDateTime paymentDate;

    @Field(name = "payment_transaction_no")
    private String paymentTransactionNo;

    @Field(name = "payment_deadline")
    private LocalDateTime paymentDeadline;

    @Field(name = "cancel_available_at")
    private LocalDateTime cancelAvailableAt;

    @Indexed
    @Field(name="group")
    private String group;

    @CreatedDate
    @Field(name = "created_at")
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Field(name = "updated_at")
    private LocalDateTime updatedAt;

    @JsonIgnore
    @Field(name = "cancel_deadline_expire")
    private Boolean cancelDeadlineExpire;
}
