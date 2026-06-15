package com.nv.bookingservice.service;

import com.nv.bookingservice.api.forms.ticket.BookingTicketMailInfo;
import com.nv.bookingservice.api.forms.ticket.CreateBookingForm;
import com.nv.bookingservice.model.document.BookingOrder;
import com.nv.bookingservice.model.product.ProductGroupPackageSchedule;

import java.util.List;

public interface MailTemplateService {
    BookingTicketMailInfo buildEmailProduct(BookingOrder bookingOrder, List<CreateBookingForm.Order> orderList, Boolean createFile);
    void createPdfBookingOrder(BookingOrder bookingOrder, List<CreateBookingForm.Order> orderList, BookingTicketMailInfo mailInfo, List<String> attachFileUrls, List<ProductGroupPackageSchedule> groupPackageSchedules, CreateBookingForm.Invoice invoice);
}
