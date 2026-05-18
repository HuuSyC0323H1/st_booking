package com.nv.bookingservice.api.view.order.native_query;

public interface BookingOrderMerchantCountNativeQuery {
    Long getTotal();
    Long getWaitingPayment();
    Long getPaid();
}
