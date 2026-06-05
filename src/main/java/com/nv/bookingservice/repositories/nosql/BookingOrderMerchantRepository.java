package com.nv.bookingservice.repositories.nosql;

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


}
