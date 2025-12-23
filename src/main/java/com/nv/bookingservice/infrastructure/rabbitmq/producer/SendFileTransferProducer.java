package com.nv.bookingservice.infrastructure.rabbitmq.producer;

import com.nv.bookingservice.infrastructure.config.ApplicationConfig;
import jakarta.annotation.Resource;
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
    @Resource
    private RabbitTemplate rabbitTemplate;
    @Resource
    private ApplicationConfig applicationConfig;

    public void sendToQueue(List<String> urlFileList) {
        try {
            rabbitTemplate.convertAndSend(applicationConfig.getStorageTransferExchange(), applicationConfig.getStorageTransferRoutingkey(), urlFileList);
        } catch (AmqpException e) {
            log.error(e.getMessage(), e);
        }
    }

    public void sendToQueue(String... url) {
        try {
            rabbitTemplate.convertAndSend(applicationConfig.getTransferFileExchange(), applicationConfig.getTransferFileRoutingKey(), url);
        } catch (
                AmqpException e) {
            log.error(e.getMessage(), e);
        }
    }
}
