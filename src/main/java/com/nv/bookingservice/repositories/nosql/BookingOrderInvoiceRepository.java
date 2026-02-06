package com.nv.bookingservice.repositories.nosql;

import com.nv.bookingservice.model.document.BookingOrderInvoice;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BookingOrderInvoiceRepository extends MongoRepository<BookingOrderInvoice, String> {
}
