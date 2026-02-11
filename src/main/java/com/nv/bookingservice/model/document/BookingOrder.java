package com.nv.bookingservice.model.document;

import lombok.Data;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import org.springframework.data.redis.core.index.Indexed;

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
    @Field("payment_status")
    private Integer paymentStatus;

    @Field("service_status")
    private Integer serviceStatus;

    @Field("create_booking_order_merchant")
    private Boolean createBookingOrderMerchant;

    @Field("process")
    private Integer process;

    @Field("invoice_number")
    private String invoiceNumber;

    @Field("booking_order")
    private String bookingOrder;

    @Indexed
    @Field("request_time")
    private String requestTime;

    @Field("total_price")
    private Double totalPrice;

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

    @Field("reason_cancel")
    private String reasonCancel;

    @Field("more_info")
    private Map<String, Object> moreInfo;

    @Field("channel")
    private String channel;

    @Field("payment_method")
    private String paymentMethod;

    @Field("payment_gateway")
    private String paymentGateway;

    @Field("payment_amount")
    private Double paymentAmount;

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
}
