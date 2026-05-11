package com.nv.bookingservice.repositories.nosql;


import com.nv.bookingservice.api.view.order.native_query.BookingOrderCountNativeQuery;
import com.nv.bookingservice.model.document.BookingOrder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.Aggregation;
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

    boolean existsByInvoiceNumber(String number);

    @Aggregation(pipeline = {
            "{ $group: { " +
                    "_id: null, " +
                    "total: { $sum: 1 }, " +
                    "awaitConfirm: { $sum: { $cond: [ { $eq: ['$order_status', 'AWAIT_CONFIRM'] }, 1, 0 ] } }, " +
                    "confirm: { $sum: { $cond: [ { $eq: ['$order_status', 'CONFIRM'] }, 1, 0 ] } } " +
                    "} }"
    })
    BookingOrderCountNativeQuery countBookingOrders();
}
