package com.nv.bookingservice.service.order;

import com.nv.bookingservice.api.forms.order.BookingOrderCustomerConfirmForm;
import com.nv.bookingservice.api.forms.order.BookingOrderCustomerUpdateForm;
import com.nv.bookingservice.api.view.ResponseObject;
import com.nv.bookingservice.api.view.order.BookingOrderCustomerCountView;
import com.nv.bookingservice.api.view.order.BookingOrderCustomerPageView;
import com.nv.bookingservice.api.view.order.BookingOrderCustomerView;
import com.nv.bookingservice.api.view.order.BookingOrderItemView;
import com.nv.bookingservice.infrastructure.exception.ResourceNotFound;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface SysBookingOrderCustomerService {

    Page<BookingOrderCustomerPageView> searchBookingOrderCustomer(String code,
                                                                  String orderCode,
                                                                  String startDate,
                                                                  String endDate,
                                                                  Integer status,
                                                                  Pageable pageable);

    BookingOrderCustomerView<BookingOrderItemView> detailBookingOrderCustomer(String id) throws ResourceNotFound;

    ResponseObject confirmBookingOrderCustomer(BookingOrderCustomerConfirmForm request) throws ResourceNotFound;

    ResponseObject updateBookingOrderCustomer(BookingOrderCustomerUpdateForm request) throws ResourceNotFound;
}
