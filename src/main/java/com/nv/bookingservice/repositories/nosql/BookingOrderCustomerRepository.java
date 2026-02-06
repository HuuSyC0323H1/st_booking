package com.nv.bookingservice.repositories.nosql;

import com.nv.bookingservice.model.document.BookingOrderCustomer;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BookingOrderCustomerRepository extends MongoRepository<BookingOrderCustomer, String> {
}
