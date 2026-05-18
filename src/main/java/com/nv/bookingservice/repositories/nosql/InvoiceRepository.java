package com.nv.bookingservice.repositories.nosql;

import com.nv.bookingservice.api.view.invoice.native_query.InvoiceCountNativeQuery;
import com.nv.bookingservice.api.view.order.native_query.BookingOrderCountNativeQuery;
import com.nv.bookingservice.model.document.Invoice;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.Aggregation;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface InvoiceRepository extends MongoRepository<Invoice,String> {
    Page<Invoice> findByInvoiceStatus(Integer invoiceStatus, Pageable pageable);

    boolean existsByOutputInvoiceNumber(String number);

    Invoice findByOrderCode(String orderCode);
    Page<Invoice> findByOrderCode (String orderCode,Pageable pageable);

    @Aggregation(pipeline = {
            "{ $group: { " +
                    "_id: null, " +
                    "total: { $sum: 1 }, " +
                    "awaiting: { $sum: { $cond: [ { $eq: [\"$invoice_status\", 0] }, 1, 0 ] } }, " +
                    "exported: { $sum: { $cond: [ { $eq: [\"$invoice_status\", 1] }, 1, 0 ] } } " +
                    "} }"
    })
    InvoiceCountNativeQuery countInvoice();

}
