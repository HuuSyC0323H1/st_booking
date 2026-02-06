package com.nv.bookingservice.service.order;

import com.nv.bookingservice.api.view.order.BookingOrderCustomerPageView;
import com.nv.bookingservice.api.view.order.BookingOrderCustomerView;
import com.nv.bookingservice.infrastructure.exception.ResourceNotFound;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface SysBookingOrderCustomerService {

    Page<BookingOrderCustomerPageView> searchBookingOrderCustomer(String code,
                                                                  String orderCode,
                                                                  String updatedAt,
                                                                  Integer status,
                                                                  Pageable pageable);

    BookingOrderCustomerView detailBookingOrderCustomer(String id) throws ResourceNotFound;
}
