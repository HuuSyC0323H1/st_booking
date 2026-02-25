package com.nv.bookingservice.infrastructure.rabbitmq.consumer;

import com.nv.bookingservice.infrastructure.rabbitmq.message.PaymentTransactionMessage;
import com.nv.bookingservice.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Component
@Slf4j
@RequiredArgsConstructor
public class PaymentTransactionConsumer {
    private final OrderService orderService;

    @RabbitListener(queues = "${nvsys.handler.payment.transaction.queue}")
    public void message(PaymentTransactionMessage message) {
        log.info(message.toString());
        orderService.updatePaymentStatus(message.getOrderCode(), message.getTransactionNo(), message.getPaymentDate(),
                message.getPaymentStatus(), message.getAmount());
    }

    @EventListener(ApplicationReadyEvent.class)
    public void consumer() {
        PaymentTransactionMessage message = new PaymentTransactionMessage(
                "1770946399687U5",
                "TRANS789",
                "20260213153045",
                1,
                1100000L
        );
        message(message);
    }
}
