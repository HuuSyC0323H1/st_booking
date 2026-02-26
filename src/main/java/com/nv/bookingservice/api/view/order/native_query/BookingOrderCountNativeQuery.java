package com.nv.bookingservice.api.view.order.native_query;

public interface BookingOrderCountNativeQuery {

    Long getTotal();

    Long getAwaitConfirm();

    Long getConfirm();
}
