package com.nv.bookingservice.service;

import com.nv.bookingservice.api.forms.CreatePaymentForm;
import com.nv.bookingservice.api.forms.ticket.CreatePayment;
import com.nv.bookingservice.infrastructure.constants.ErrorCode;
import com.nv.bookingservice.infrastructure.constants.PaymentStatus;
import com.nv.bookingservice.infrastructure.exception.NVException;
import com.nv.bookingservice.infrastructure.proxy.PaymentProxy;
import com.nv.bookingservice.model.document.BookingOrder;
import com.nv.bookingservice.model.document.PaymentLog;
import com.nv.bookingservice.repositories.PaymentLogRepository;
import com.nv.bookingservice.repositories.nosql.BookingOrderRepository;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class PaymentService {

    @Resource
    private PaymentLogRepository paymentLogRepository;
    @Resource
    private PaymentProxy paymentProxy;
    @Autowired
    private BookingOrderRepository bookingOrderRepository;

    public <T extends CreatePayment> String createPaymentInfo(T form, String orderCode, Long userId,
                                                              String username, Boolean isRegenerate) {
        CreatePaymentForm createPaymentForm = new CreatePaymentForm();
        createPaymentForm.setUsername(username);
        createPaymentForm.setUserId(userId);
        createPaymentForm.setPaymentGWCode(form.getPaymentGatewayCode());
        if (form.getPaymentGatewayCode().equals("VNP")) {
            createPaymentForm.setPaymentGWCode("VNPV2");
        }
        createPaymentForm.setPaymentMethodCode(form.getPaymentMethod());
        createPaymentForm.setOrderType(form.getType());
        createPaymentForm.setEmail(form.getCustomer().getEmail());
        createPaymentForm.setAmount(form.getPaymentAmount().longValue());
        createPaymentForm.setDiscount(0L);
        createPaymentForm.setMobile(form.getCustomer().getPhone());
        createPaymentForm.setFullname(form.getCustomer().getName());
        createPaymentForm.setLangCode(form.getLang() == null ? "vi" : form.getLang());
        createPaymentForm.setOrderInfo("Đơn hàng " + orderCode);
        createPaymentForm.setOrderCode(orderCode);
        createPaymentForm.setChannel(form.getChannel());

        if (Boolean.FALSE.equals(isRegenerate)) {
            PaymentLog paymentLog = new PaymentLog();
            paymentLog.setOrderCode(orderCode);
            paymentLog.setStatus(PaymentStatus.PENDING.getValue());
            paymentLog.setUserId(userId);
            paymentLog.setTotalPrice(form.getPaymentAmount());
            paymentLog.setOrders(List.of(orderCode));
            paymentLogRepository.save(paymentLog);
        } else {
            BookingOrder bookingOrder = bookingOrderRepository.findByOrderCode(orderCode);
            if (bookingOrder != null && bookingOrder.getCreatedAt().plusMinutes(30).isAfter(LocalDateTime.now())) {
                throw new NVException(ErrorCode.ORDER_EXPIRE);
            }
        }

        return paymentProxy.createPayment(createPaymentForm);
    }
}
