package com.nv.bookingservice.service.order;

import com.nv.bookingservice.api.view.ResponseObject;
import com.nv.bookingservice.api.view.order.BookingOrderPageView;
import com.nv.bookingservice.api.view.order.BookingOrderView;
import com.nv.bookingservice.api.forms.order.ConfirmBookingOrderForm;
import com.nv.bookingservice.infrastructure.exception.ResourceNotFound;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface SysBookingOrderService {

    Page<BookingOrderPageView> searchBookingOrder(String code,
                                                  Integer provinceId,
                                                  String startDate,
                                                  String endDate,
                                                  List<String> orderStatus,
                                                  String nameProduct,
                                                  Integer productPackageId,
                                                  String peopleOrder,
                                                  String phone,
                                                  String email,
                                                  Integer productType,
                                                  String channel,
                                                  List<Integer> paymentStatus,
                                                  Double minPrice,
                                                  Double maxPrice,
                                                  Pageable pageable);

    BookingOrderView detailBookingOrder(String orderId) throws ResourceNotFound;

    ResponseObject confirmBookingOrder(ConfirmBookingOrderForm request) throws ResourceNotFound;
}
