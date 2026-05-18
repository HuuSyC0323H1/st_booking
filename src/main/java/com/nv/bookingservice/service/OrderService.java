package com.nv.bookingservice.service;

import com.nv.bookingservice.api.forms.RefundRequestForm;
import com.nv.bookingservice.api.view.OrderView;
import com.nv.bookingservice.api.view.PaymentInfoView;
import com.nv.bookingservice.api.view.order.RefundRequestView;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.Map;

/**
 * @author Tieppv
 * @date 10/30/2025 - 3:29 PM
 * Description:
 */
@SuppressWarnings({"java:S107"})
public interface OrderService {
    Page<OrderView> search(String orderName, List<String> orderStatus, String orderType, String langCode,
                           Integer page, Integer size);

    OrderView getDetail(String orderCode, String langCode);

    List<OrderView> getListDetail(String orderCode, String langCode);

    PaymentInfoView getPaymentInfo(String orderCode, String langCode);


    Map<String, Object> paymentAgain(String orderCode, String langCode);


    String cancelOrder(String orderCode, String reason, String langCode);

    void updatePaymentStatus(String orderCode, String orderId, String transactionCode, String payDate, Integer status, Long amount, String paymentGateway);

    RefundRequestView createRefundRequest(RefundRequestForm refundRequestForm);
}
