package com.nv.bookingservice.repositories.nosql;

import com.nv.bookingservice.api.view.order.native_query.BookingOrderCustomerCountNativeQuery;
import com.nv.bookingservice.api.view.order.native_query.BookingOrderMerchantCountNativeQuery;
import com.nv.bookingservice.model.document.BookingOrderCustomer;
import org.springframework.data.mongodb.repository.Aggregation;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Collection;

@Repository
public interface BookingOrderCustomerRepository extends MongoRepository<BookingOrderCustomer, String> {

    @Query(value = "{ 'orderCode': ?0 }" )
    BookingOrderCustomer findByOrderCode(String orderCode);

    @Aggregation(pipeline = {
            "{ $group: { " +
                    "_id: null, " +
                    "total: { $sum: 1 }, " +
                    "waitingRefund: { $sum: { $cond: [ { $eq: [\"$status\", 6] }, 1, 0 ] } }, " +
                    "refunded: { $sum: { $cond: [ { $eq: [\"$status\", 4] }, 1, 0 ] } }, " +
                    "waitUpdate: { $sum: { $cond: [ { $eq: [\"$status\", -1] }, 1, 0 ] } } " +
                    "} }"
    })
    BookingOrderCustomerCountNativeQuery countBookingOrderCustomer();
}
