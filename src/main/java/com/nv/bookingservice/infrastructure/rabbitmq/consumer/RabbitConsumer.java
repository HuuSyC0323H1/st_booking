package com.nv.bookingservice.infrastructure.rabbitmq.consumer;

import com.nv.bookingservice.infrastructure.ezcloud.payload.request.CancelBookingRequest;
import com.nv.bookingservice.infrastructure.rabbitmq.message.UpdateRateMessage;
import com.nv.bookingservice.service.TicketBookingService;
import com.nv.bookingservice.service.product.ProductService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class RabbitConsumer {

    @Resource
    private ProductService productService;
    @Resource
    private TicketBookingService ticketBookingService;

    @RabbitListener(queues = "${update.rate.service.queue}")
    public void message(UpdateRateMessage message) {
        log.info(message.toString());
        if (message.getContentType().equals("services")) {
            productService.updateInfoProduct(message);
        }
    }

    @RabbitListener(queues = "${order.process.queue}")
    public void takeOrderHold(String orderCode) {
        log.info("Lấy order: {}", orderCode);
        try {
            if (StringUtils.isNotBlank(orderCode)) {
                ticketBookingService.cancelBooking(
                        CancelBookingRequest.builder()
                                .type("PRODUCT")
                                .orderCode(orderCode)
                                .build()
                );
            }
        } catch (Exception e) {
            log.error("takeOrderHold: {}, {}", e, e.getMessage());
        }
    }
}

