package com.nv.bookingservice.repositories.nosql;

import com.nv.bookingservice.api.view.invoice.native_query.InvoiceCountNativeQuery;
import com.nv.bookingservice.api.view.order.native_query.BookingOrderMerchantCountNativeQuery;
import com.nv.bookingservice.model.document.BookingOrderMerchant;
import org.springframework.data.mongodb.repository.Aggregation;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;

@Repository
public interface BookingOrderMerchantRepository extends MongoRepository<BookingOrderMerchant, String> {

    boolean existsByOrderCode(String orderCode);

    @Query(value = "{ 'orderCode': ?0 }" )
    BookingOrderMerchant findByOrderCode(String orderCode);

    List<BookingOrderMerchant> findBookingOrderMerchantByOrderCodeIn(Collection<String> codes);

    @Aggregation(pipeline = {
            "{ $group: { " +
                    "_id: null, " +
                    "total: { $sum: 1 }, " +
                    "waitingPayment: { $sum: { $cond: [ { $eq: [\"$status\", 0] }, 1, 0 ] } }, " +
                    "paid: { $sum: { $cond: [ { $eq: [\"$status\", 1] }, 1, 0 ] } } " +
                    "} }"
    })
    BookingOrderMerchantCountNativeQuery countBookingOrderMerchant();
}
