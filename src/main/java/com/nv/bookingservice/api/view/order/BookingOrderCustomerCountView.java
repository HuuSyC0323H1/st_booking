package com.nv.bookingservice.api.view.order;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class BookingOrderCustomerCountView {
    private Long total;
    private Long waitingRefund;
    private Long refunded;
    private Long waitUpdate;
}
