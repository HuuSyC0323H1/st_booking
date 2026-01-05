package com.nv.bookingservice.infrastructure.rabbitmq.consumer;
import com.nv.bookingservice.infrastructure.rabbitmq.message.MerchantLockedMessage;
import com.nv.bookingservice.service.product.ProductService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
@Component
@Slf4j
public class LockMerchantConsumer {

    @Resource
    private ProductService productService;

    @RabbitListener(queues = "${booking.lock.merchant.queue}")
    @Transactional
    public void message(MerchantLockedMessage message) {

        log.info("Receive lock merchant message: {}", message);

        String uuidAccount = message.getUuidAccount();
        if (uuidAccount == null || uuidAccount.isBlank()) {
            log.warn("uuidAccount is null or empty, skip");
            return;
        }
        productService.hideAllProductByMerchant(uuidAccount);
    }
}
