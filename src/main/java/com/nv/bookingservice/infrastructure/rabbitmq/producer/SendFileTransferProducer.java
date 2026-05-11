package com.nv.bookingservice.infrastructure.rabbitmq.producer;

import com.nv.bookingservice.infrastructure.config.ApplicationConfig;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import java.io.File;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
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

    public String transferFile(String url) {
        String cdn = applicationConfig.getCdnUrl();
        String bucketTmp = applicationConfig.getBucketTmp();
        String bucketService = applicationConfig.getBucketService();
        String datePath = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
        String fileName = url.substring(url.lastIndexOf("/") + 1);
        String path = Paths.get("data_files/post_files/image/pay", datePath, fileName)
                .toString()
                .replace(File.separator, "/");
        if (url.startsWith(cdn)) {
            sendToQueue(
                    url.substring(cdn.length() + bucketTmp.length() + 1),
                    path,
                    bucketTmp,
                    bucketService
            );
        }
        return path;
    }
}
