package com.nv.bookingservice.infrastructure.rabbitmq.producer;

import com.nv.bookingservice.infrastructure.config.ApplicationConfig;
import com.nv.bookingservice.infrastructure.rabbitmq.message.MailInfoMessage;
import com.nv.bookingservice.infrastructure.rabbitmq.message.SendMailMessage;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * @author Tieppv
 * @date 11/3/2025 - 10:36 AM
 * Description:
 */
@Component
@Slf4j
public class SendMailProducer {
    @Autowired
    private RabbitTemplate rabbitTemplate;

    @Resource
    private ApplicationConfig applicationConfig;

    @Value("${booking.send.mail.exchange}")
    private String bookingSendMailExchange;

    @Value("${booking.send.mail.routingkey}")
    private String bookingSendMailRoutingkey;

    public void sendToQueue(SendMailMessage message) {
        try {
            rabbitTemplate.convertAndSend(bookingSendMailExchange, bookingSendMailRoutingkey, message);
        } catch (AmqpException e) {
            log.error(e.getMessage(), e);
        }
    }

    public void sendMailToQueue(MailInfoMessage message) {
        try {
            rabbitTemplate.convertAndSend(applicationConfig.getSendMailExchange(), applicationConfig.getSendMailRoutingKey(), message);
        } catch (AmqpException e) {
            log.error(e.getMessage(), e);
        }
    }
}
