package com.nv.bookingservice.infrastructure.rabbitmq.producer;

import com.nv.bookingservice.infrastructure.config.ApplicationConfig;
import com.nv.bookingservice.infrastructure.rabbitmq.message.UpdateRateMessage;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class UpdateRateProducer {
    @Resource
    private RabbitTemplate rabbitTemplate;

    @Resource
    private ApplicationConfig applicationConfig;

    public void sendToQueue(UpdateRateMessage message) {
        try {
            rabbitTemplate.convertAndSend(applicationConfig.getUpdateRateExchange(),
                    applicationConfig.getUpdateRateRoutingKey(), message);
        } catch (AmqpException e) {
            log.error(e.getMessage(), e);
        }
    }
}
