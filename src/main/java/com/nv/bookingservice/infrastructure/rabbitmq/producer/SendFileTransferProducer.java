package com.nv.bookingservice.infrastructure.rabbitmq.producer;

import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author Tieppv
 * @date 12/9/2025 - 3:02 PM
 * Description:
 */
@Component
@Slf4j
public class SendFileTransferProducer {
    @Autowired
    private RabbitTemplate rabbitTemplate;

    @Value("${storage.transfer.exchange}")
    private String storageTransferExchange;

    @Value("${storage.transfer.routingkey}")
    private String storageTransferRoutingkey;

    public void sendToQueue(List<String> urlFileList) {
        try {
            rabbitTemplate.convertAndSend(storageTransferExchange, storageTransferRoutingkey, urlFileList);
        } catch (AmqpException e) {
            log.error(e.getMessage(), e);
        }
    }
}
