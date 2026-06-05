package com.nv.bookingservice.repositories.nosql;


import com.nv.bookingservice.model.document.BookingOrder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @author Tieppv
 * @date 10/9/2025 - 2:23 PM
 * Description:
 */
@Repository
public interface BookingOrderRepository extends MongoRepository<BookingOrder, String> {
    Boolean existsByOrderCode(String orderCode);

    BookingOrder findByOrderCode(String orderCode);

    List<BookingOrder> findAllByGroup(String group);

    List<BookingOrder> findAllByOrderCodeIn(List<String> orderCodes);

    Page<BookingOrder> findAllByOrderCodeIn(List<String> orderCodes, Pageable pageable);

    BookingOrder findByPartnerOrderCode(String partnerOrderCode);

    List<BookingOrder> findByOrderCodeIn(List<String> orderCodes);

    List<BookingOrder> findByOrderStatusAndPaymentDeadlineBefore(String orderStatus, LocalDateTime time);

    List<BookingOrder> findByOrderStatusAndCreatedAtBefore(String orderStatus, LocalDateTime time);

    List<BookingOrder> findByIdIn(List<String> ids);



}
