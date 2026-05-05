package com.nv.bookingservice.api.forms.ticket;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * @author Tieppv
 * @date 11/23/2025 - 10:43 PM
 * Description:
 */
@SuppressWarnings("java:S1068")
@Data
public class BookingTicketMailInfo {
    private String orderCode;
    private String email;
    private String phone;
    private String fullName;
    private String serviceName;
    private String checkInDate;
    private String ticketDetail;
    private String totalPrice;
    private String discountAmount;
    private String savingAmount;
    private String createdAt;
    private String status;
    private String statusCode;
    private Integer serviceStatus;
    private Integer paymentStatus;
    private String paymentDeadline;
    private String paymentTime;
    private String requester;
    private String requestTime;
    private String reason;
    private String bookingOrder;
    private String timeCancelFree;
    private String dateCancelFree;
    private String timeNotRefund;
    private String dayNotRefund;
    private List<String> advertises;
    private List<ItemOrder> items;
    private String mailReceiver;
    private List<String> attachedFiles;

    @Getter
    @Setter
    public static class ItemOrder {
        private Long productId;
        private String productName;
        private String productThumbnail;
        private String productTypeCode;
        private String productTypeName;
        private String productPackageName;
        private List<String> surcharges;
        private List<QuantilyObject> objects;
    }

    @Getter
    @Setter
    public static class QuantilyObject {
        private String objectName;
        private String quantity;
    }
}
