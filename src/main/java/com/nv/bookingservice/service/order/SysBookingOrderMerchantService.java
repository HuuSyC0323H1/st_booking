package com.nv.bookingservice.service.order;

import com.nv.bookingservice.api.forms.order.BookingOrderExportForm;
import com.nv.bookingservice.api.forms.order.BookingOrderMerchantConfirmForm;
import com.nv.bookingservice.api.view.ResponseObject;
import com.nv.bookingservice.api.view.order.BookingOrderItemView;
import com.nv.bookingservice.api.view.order.BookingOrderMerchantCountView;
import com.nv.bookingservice.api.view.order.BookingOrderMerchantPageView;
import com.nv.bookingservice.api.view.order.BookingOrderMerchantView;
import com.nv.bookingservice.infrastructure.exception.ResourceNotFound;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;

public interface SysBookingOrderMerchantService {

    Page<BookingOrderMerchantPageView> searchBookingOrderMerchant(String code,
                                                                  String transactionCode,
                                                                  String startDate,
                                                                  String endDate,
                                                                  Integer status,
                                                                  Pageable pageable);

    BookingOrderMerchantView<BookingOrderItemView> detailBookingOrderMerchant(String id, Pageable pageable) throws ResourceNotFound;

    ResponseObject confirmBookingOrderMerchant(BookingOrderMerchantConfirmForm request) throws ResourceNotFound;

    ResponseEntity<byte[]> exportExcel(@Valid BookingOrderExportForm request);

    ResponseEntity<byte[]> exportInDetail(String id) throws ResourceNotFound;


}
