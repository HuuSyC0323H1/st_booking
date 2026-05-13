package com.nv.bookingservice.repositories.nosql;

import com.nv.bookingservice.model.document.BookingOrderCustomer;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Collection;

@Repository
public interface BookingOrderCustomerRepository extends MongoRepository<BookingOrderCustomer, String> {

    @Query(value = "{ 'orderCode': ?0 }" )
    BookingOrderCustomer findByOrderCode(String orderCode);
}
