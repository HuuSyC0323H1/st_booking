package com.nv.bookingservice.service;


import com.nv.bookingservice.api.forms.product.ApproveForm;
import com.nv.bookingservice.api.forms.ticket.BookingTicketMailInfo;
import com.nv.bookingservice.api.forms.ticket.BookingTicketSuccessMailInfo;
import com.nv.bookingservice.model.MailTemplate;
import com.nv.bookingservice.model.product.Product;
import com.nv.bookingservice.model.product.ProductPackageProgram;

/**
 * @author Tieppv
 * @date 11/23/2025 - 10:37 PM
 * Description:
 */
public interface MailService {
    void sendMailOrderTicketCreated(BookingTicketMailInfo bookingTicketMailInfo);
    void sendMailOrderTicketSuccess(BookingTicketSuccessMailInfo bookingTicketSuccessMailInfo);
    void sendMailOrderTicketCanceled(String customerName, String email,
                                     String orderCode, String reason, String timeRefund);
    void sendMail(MailTemplate mailTemplate, String typeMail, String mailReceiver, Product product, ApproveForm req, ProductPackageProgram program, String merchantName);
}
