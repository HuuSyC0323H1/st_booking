package com.nv.bookingservice.service;


import com.nv.bookingservice.api.forms.ticket.AddTicketCartForm;
import com.nv.bookingservice.api.forms.ticket.BookingTicketMailInfo;
import com.nv.bookingservice.api.forms.ticket.CreateBookingForm;
import com.nv.bookingservice.api.view.CartView;
import com.nv.bookingservice.api.view.PaymentGatewayView;
import com.nv.bookingservice.api.view.ticket.BookingDetailView;
import com.nv.bookingservice.api.view.ticket.CreateBookingView;
import com.nv.bookingservice.api.view.ticket.TicketBookingDetailView;
import com.nv.bookingservice.infrastructure.ezcloud.payload.request.CancelBookingRequest;
import com.nv.bookingservice.infrastructure.ezcloud.payload.request.HandleResultRequest;
import com.nv.bookingservice.model.document.BookingOrder;
import com.nv.bookingservice.model.product.ProductGroupPackageSchedule;
import jakarta.servlet.http.HttpServletRequest;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @author Tieppv
 * @date 10/22/2025 - 5:07 AM
 * Description:
 */
public interface TicketBookingService {
    List<PaymentGatewayView> getPaymentMethods(String langCode);

    CreateBookingView createBooking(CreateBookingForm form, Boolean isFromCart, HttpServletRequest request);

    TicketBookingDetailView getDetail(String bookingCode, String customerEmail, String orderCode, String langCode);

    BookingDetailView getDetail(String code, String langCode);

    void cancelBooking(CancelBookingRequest request);

    void confirmPayment(BookingOrder order, String orderId, String transactionNo, String payDate, Integer status, LocalDateTime paymentDate);

    void handleResult(HandleResultRequest request);

    CartView addToCart(AddTicketCartForm request, HttpServletRequest httpRequest);


    String regeneratePaymentCode(CreateBookingForm form, String orderCode);

    BookingTicketMailInfo buildEmailProduct(BookingOrder bookingOrder, List<CreateBookingForm.Order> orderList, Boolean createFile);

    void createPdfBookingOrder(BookingOrder bookingOrder, List<CreateBookingForm.Order> orderList, BookingTicketMailInfo mailInfo, List<String> attachFileUrls, List<ProductGroupPackageSchedule> groupPackageSchedules, CreateBookingForm.Invoice invoice);

    void findUserToolNotificationRecipient(List<BookingOrder> bookingOrders, String orderCode, String className, String methodName, Boolean isCombineNotify, String code1, String code2);

    String reCreate(String orderCode);

}
