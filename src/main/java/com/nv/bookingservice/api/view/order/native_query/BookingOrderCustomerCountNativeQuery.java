package com.nv.bookingservice.api.view.order.native_query;

public interface BookingOrderCustomerCountNativeQuery {
    Long getTotal();
    Long getWaitingRefund();
    Long getRefunded();
    Long getWaitUpdate();
}
