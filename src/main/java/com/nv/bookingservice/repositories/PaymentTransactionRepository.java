package com.nv.bookingservice.repositories;

import com.nv.bookingservice.model.document.PaymentTransaction;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PaymentTransactionRepository extends MongoRepository<PaymentTransaction, String> {
    PaymentTransaction findFirstByOrderCodeAndOrderTypeOrderByOrderCreateDesc(String orderCode, String orderType);
}
