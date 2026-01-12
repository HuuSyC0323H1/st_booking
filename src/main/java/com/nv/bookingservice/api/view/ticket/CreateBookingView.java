package com.nv.bookingservice.api.view.ticket;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

/**
 * @author Tieppv
 * @date 11/3/2025 - 2:16 AM
 * Description:
 */
@SuppressWarnings("java:S1068")
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CreateBookingView {
    private String bookingCode;     // mã giao dịch
    private String paymentData;     // thông tin đơn hàng
    private String orderCode;       // mã đơn hàng
    private String orderId;
}
