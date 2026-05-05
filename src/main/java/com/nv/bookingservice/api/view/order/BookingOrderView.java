package com.nv.bookingservice.api.view.order;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.nv.bookingservice.model.document.BookingOrderMerchant;
import com.nv.bookingservice.model.document.Invoice;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class BookingOrderView {

    private String id;

    private String orderName;

    private Long userId;

    private String orderCode;

    private String orderType;

    private String orderStatus;

    private Integer serviceStatus;

    private Integer paymentStatus;

    private String nameMerchant;

    private String requestTime;

    private Double totalPrice;

    private BigDecimal discountAmount;

    private String partnerCode;

    private String partnerOrderCode;

    private String uuidAccountStaff;

    private String invoiceNumber;

    private List<FileBookingOrderView> files;

    private List<String> attachFileUrls;

    private List<BookingOrderItemView> items;

    private Map<String, Object> moreInfo;

    private String channel;

    private String paymentMethod;

    private String paymentGateway;

    private Double paymentAmount;

    private String paymentDate;

    private String paymentTransactionNo;

    private String paymentDeadline;

    private String group;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    private BookingOrderMerchant bookingMerchant;

    private Invoice invoice;
}
