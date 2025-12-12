package com.nv.bookingservice.repositories;

import com.nv.bookingservice.model.document.Cart;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author Tieppv
 * @date 10/29/2025 - 1:25 PM
 * Description:
 */
@Repository
public interface CartRepository extends MongoRepository<Cart,String> {
    Cart findByUserId(Long userId);

    @Query("{ 'items.type': 'TICKET' }")
    List<Cart> findAllHasTicketItems();
}
