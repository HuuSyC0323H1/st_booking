package com.nv.bookingservice.repositories.nosql;

import com.nv.bookingservice.model.document.Order;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;

/**
 * @author Tieppv
 * @date 5/30/2025 - 10:21 AM
 * Description:
 */
@EnableMongoRepositories
public interface OrderRepository extends MongoRepository<Order, String> {
    Order findByOrderId(String orderId);

    Order findByOrderIdAndCode(String orderId, String code);

    Order findByCodeAndType(String orderCode, String type);

    Boolean existsByCode(String code);
}
