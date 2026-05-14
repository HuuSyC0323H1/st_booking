package com.nv.bookingservice.api.view.invoice.native_query;

public interface InvoiceCountNativeQuery {
    Long getTotal();

    Long getAwaiting();

    Long getExported();
}
