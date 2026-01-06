package com.nv.bookingservice.infrastructure.rabbitmq.consumer;

import com.nv.bookingservice.infrastructure.rabbitmq.message.MerchantLockedMessage;
import com.nv.bookingservice.service.product.ProductService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class LockMerchantConsumer {

    @Resource
    private ProductService productService;

    @RabbitListener(
            queues = "${booking.lock.merchant.queue}",
            containerFactory = "rabbitListenerContainerFactory"
    )
    public void message(MerchantLockedMessage message) {
        try {
            log.debug("Received lock merchant message: {}", message);
            String uuidAccount = message.getUuidAccount();
            Integer status = message.getStatus();
            if (uuidAccount == null || uuidAccount.isBlank()) {
                log.warn("uuidAccount is null or empty, skip message");
                return;
            }
            if (status == null || (status != 1 && status != 3)) {
                log.warn("Invalid status {}, skip message", status);
                return;
            }
            productService.hideAllProductByMerchant(uuidAccount, status);
        } catch (Exception e) {
            log.error("Error processing merchant lock message: {}", message, e);
        }
    }
}
