package com.nv.bookingservice.service;

import com.nv.bookingservice.api.forms.CreatePaymentForm;
import com.nv.bookingservice.api.forms.ticket.CreatePayment;
import com.nv.bookingservice.infrastructure.constants.PaymentStatus;
import com.nv.bookingservice.infrastructure.proxy.PaymentProxy;
import com.nv.bookingservice.model.document.PaymentLog;
import com.nv.bookingservice.repositories.PaymentLogRepository;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PaymentService {

    @Resource
    private PaymentLogRepository paymentLogRepository;
    @Resource
    private PaymentProxy paymentProxy;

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
        }

        return paymentProxy.createPayment(createPaymentForm);
    }
}
