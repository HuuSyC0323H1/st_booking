package com.nv.bookingservice.service.order;

import com.nv.bookingservice.api.forms.order.BookingOrderCustomerConfirmForm;
import com.nv.bookingservice.api.forms.order.BookingOrderCustomerUpdateForm;
import com.nv.bookingservice.api.view.ResponseObject;
import com.nv.bookingservice.api.view.order.*;
import com.nv.bookingservice.infrastructure.exception.ResourceNotFound;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.Date;

public interface SysBookingOrderCustomerService {

    Page<BookingOrderCustomerPageView> searchBookingOrderCustomer(String code,
                                                                  String orderCode,
                                                                  String startDate,
                                                                  String endDate,
                                                                  Integer status,
                                                                  Pageable pageable);

    BookingOrderCustomerView<BookingOrderItemView> detailBookingOrderCustomer(String id) throws ResourceNotFound;

    DetailRefundRequestView confirmBookingOrderCustomer(BookingOrderCustomerConfirmForm request);

    DetailRefundRequestView updateBookingOrderCustomer(BookingOrderCustomerUpdateForm request);

    Page<PageRefundRequestView> search(String requestCode, String orderCode, LocalDateTime startDate, LocalDateTime endDate, Integer status, Pageable pageable);

    DetailRefundRequestView detail(String id);
}
