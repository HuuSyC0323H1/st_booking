package com.nv.bookingservice.infrastructure.rabbitmq.consumer;

import com.nv.bookingservice.infrastructure.rabbitmq.message.PaymentTransactionMessage;
import com.nv.bookingservice.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@RequiredArgsConstructor
public class PaymentTransactionConsumer {
    private final OrderService orderService;

    @RabbitListener(queues = "${nvsys.handler.payment.transaction.queue}")
    public void message(PaymentTransactionMessage message) {
        log.info(message.toString());
        try {
            orderService.updatePaymentStatus(message.getOrderCode(), message.getTransactionNo(), message.getPaymentDate(),
                    message.getPaymentStatus(), message.getAmount(), message.getPaymentGateway());
        } catch (Exception e) {
            e.printStackTrace();
            log.error(e.getMessage());
        }
    }
}
