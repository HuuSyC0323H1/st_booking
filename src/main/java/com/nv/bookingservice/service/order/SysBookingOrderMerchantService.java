package com.nv.bookingservice.service.order;

import com.nv.bookingservice.api.forms.order.BookingOrderMerchantConfirmForm;
import com.nv.bookingservice.api.view.ResponseObject;
import com.nv.bookingservice.api.view.order.BookingOrderMerchantPageView;
import com.nv.bookingservice.api.view.order.BookingOrderMerchantView;
import com.nv.bookingservice.infrastructure.exception.ResourceNotFound;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface SysBookingOrderMerchantService {

    Page<BookingOrderMerchantPageView> searchBookingOrderMerchant(String code,
                                                                  String transactionCode,
                                                                  String startDate,
                                                                  String endDate,
                                                                  Integer status,
                                                                  Pageable pageable);

    BookingOrderMerchantView detailBookingOrderMerchant(String id) throws ResourceNotFound;

    ResponseObject confirmBookingOrderMerchant(BookingOrderMerchantConfirmForm request) throws ResourceNotFound;
}
