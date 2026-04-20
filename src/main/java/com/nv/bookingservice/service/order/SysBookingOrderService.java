package com.nv.bookingservice.service.order;

import com.nv.bookingservice.api.forms.order.BookingOrderCancelForm;
import com.nv.bookingservice.api.forms.order.BookingOrderExportForm;
import com.nv.bookingservice.api.forms.order.FileBookingOrderForm;
import com.nv.bookingservice.api.view.ResponseObject;
import com.nv.bookingservice.api.view.order.BookingOrderCountView;
import com.nv.bookingservice.api.view.order.BookingOrderPageView;
import com.nv.bookingservice.api.view.order.BookingOrderView;
import com.nv.bookingservice.api.forms.order.ConfirmBookingOrderForm;
import com.nv.bookingservice.infrastructure.exception.ResourceNotFound;
import com.nv.bookingservice.model.document.BookingOrder;
import com.nv.bookingservice.model.document.FileBookingOrder;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;

public interface SysBookingOrderService {

    Page<BookingOrderPageView> searchBookingOrder(List<String> code,
                                                  String regionId,
                                                  String startDate,
                                                  String endDate,
                                                  List<String> orderStatus,
                                                  String nameProduct,
                                                  Integer productPackageId,
                                                  String peopleOrder,
                                                  String phone,
                                                  String email,
                                                  List<Integer> productType,
                                                  String channel,
                                                  List<Integer> paymentStatus,
                                                  Double minPrice,
                                                  Double maxPrice,
                                                  String nameMerchant,
                                                  String nameStaff,
                                                  Boolean isRequestPayment,
                                                  Pageable pageable);

    BookingOrderView detailBookingOrder(String orderId) throws ResourceNotFound;

    ResponseObject confirmBookingOrder(ConfirmBookingOrderForm request) throws ResourceNotFound;


    void exportExcel(BookingOrderExportForm request, HttpServletResponse response) throws IOException;

    ResponseObject cancelBookingOrder(BookingOrderCancelForm request);

    void saveBookingOrderCustomer(BookingOrder bookingOrder, LocalDateTime now);

    ResponseObject requestPaymentBookingOrderForMerchant(List<String> ids);

    BookingOrderCountView countBookingOrdersByOrderStatus();

}
