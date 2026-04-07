package com.nv.bookingservice.repositories;

import com.nv.bookingservice.model.document.PaymentLog;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

/**
 * @author Tieppv
 * @date 11/3/2025 - 2:10 AM
 * Description:
 */
@Repository
public interface PaymentLogRepository extends MongoRepository<PaymentLog, String> {
    PaymentLog findFirstByOrderCodeOrderByCreatedAtDesc(String orderCode);

    @Query("{ 'orders': ?0 }")
    PaymentLog findByOrders(String orderCode);

    PaymentLog findByOrderCode(String orderCode);
}
