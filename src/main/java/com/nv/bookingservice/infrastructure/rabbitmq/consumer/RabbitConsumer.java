package com.nv.bookingservice.infrastructure.rabbitmq.consumer;

import com.nv.bookingservice.infrastructure.rabbitmq.message.UpdateRateMessage;
import com.nv.bookingservice.service.product.ProductService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class RabbitConsumer {

    @Resource
    private RabbitTemplate rabbitTemplate;

    @Resource
    private ProductService productService;

    @RabbitListener(queues = "${update.rate.service.queue}")
    public void message(UpdateRateMessage message) {
        log.info(message.toString());
        if (message.getContentType().equals("services")) {
            productService.updateInfoProduct(message);
        }
    }
}

