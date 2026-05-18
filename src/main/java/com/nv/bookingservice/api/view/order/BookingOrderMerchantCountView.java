package com.nv.bookingservice.api.view.order;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class BookingOrderMerchantCountView {
    private Long total;
    private Long waitingPayment;
    private Long paid;
}
