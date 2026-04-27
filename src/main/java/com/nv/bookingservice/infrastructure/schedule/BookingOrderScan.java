package com.nv.bookingservice.infrastructure.schedule;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nv.bookingservice.api.forms.ticket.CreateBookingForm;
import com.nv.bookingservice.infrastructure.constants.BookingOrderStatus;
import com.nv.bookingservice.infrastructure.constants.Constant;
import com.nv.bookingservice.model.MailTemplate;
import com.nv.bookingservice.model.document.BookingOrder;
import com.nv.bookingservice.repositories.MailTemplateRepository;
import com.nv.bookingservice.service.MailService;
import com.nv.bookingservice.service.TicketBookingService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.listener.KeyExpirationEventMessageListener;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Component
public class BookingOrderScan extends KeyExpirationEventMessageListener {

    @Resource
    private  MongoTemplate mongoTemplate;
    @Resource
    private  MailService mailService;
    @Resource
    private  TicketBookingService ticketBookingService;

    @Resource
    private  ObjectMapper objectMapper;
    @Resource
    private  MailTemplateRepository mailTemplateRepository;

    public BookingOrderScan(RedisMessageListenerContainer listenerContainer) {
        super(listenerContainer);
    }

    // Job quest đơn đã được xuất vé nhưng chưa gửi vé cho user
    @Scheduled(cron = "${cron.order.ticket}")
    public void scanOrderTicket() {
        Query query = new Query();
        query.addCriteria(new Criteria().andOperator(
                Criteria.where("order_status").is(BookingOrderStatus.WAIT_EXPORT_INVOICED.getValue()),
                new Criteria().orOperator(
                        Criteria.where("files").ne(null),
                        Criteria.where("files").not().size(0)
                )
        ));

        List<BookingOrder> bookingOrders = mongoTemplate.find(query, BookingOrder.class);

        Map<String, List<BookingOrder>> bookingOrderMap =
                bookingOrders.stream()
                        .collect(Collectors.groupingBy(g -> {
                            CreateBookingForm.Customer customer = objectMapper.convertValue(g.getMoreInfo().get(Constant.KeyAvailable.CUSTOMER_KEY), CreateBookingForm.Customer.class);
                            return customer.getEmail();
                        }));

        for (Map.Entry<String, List<BookingOrder>> entry : bookingOrderMap.entrySet()) {
            List<BookingOrder> bookingOrderList = entry.getValue();
            MailTemplate mailTemplate = mailTemplateRepository.findByCode("EXPORT_INFO");
            bookingOrderList.forEach(order -> mailService.sendMailPaymentOrder(mailTemplate, ticketBookingService.buildEmailProduct(order,
                    objectMapper.convertValue(order.getMoreInfo().get(Constant.KeyAvailable.ORDERS), new TypeReference<>() {}),
                    false)));

            List<String> ids = bookingOrderList.stream()
                    .map(BookingOrder::getId)
                    .toList();

            Query updateQuery = new Query(Criteria.where("_id").in(ids));
            Update update = new Update().set("order_status", BookingOrderStatus.INVOICED.getValue());

            mongoTemplate.updateMulti(updateQuery, update, BookingOrder.class);
        }

    }

    @Override
    public void onMessage(Message message, byte[] pattern) {
        // Lấy key bị hết hạn
        String expiredKey = message.toString();
        log.info("Nhận sự kiện hết hạn Redis key: {}", expiredKey);

        if (expiredKey.startsWith("ORDER_AWAIT_CONFIRM:")) {
            try {
                // Tách lấy orderCode từ key "ORDER_AWAIT_CONFIRM:12345"
                String orderCode = expiredKey.split(":")[1];
                handleAutoCancelOrder(orderCode);
            } catch (Exception e) {
                log.error("Lỗi khi xử lý hủy đơn hàng tự động cho key: {}", expiredKey, e);
            }
        }
    }

    private void handleAutoCancelOrder(String orderCode) {
        log.info("Tiến hành kiểm tra và tự động hủy đơn hàng: {}", orderCode);
        Query query = new Query();
        query.addCriteria(Criteria.where("order_code").is(orderCode)
                .and("order_status").is(BookingOrderStatus.AWAIT_CONFIRM.getValue()));

        BookingOrder bookingOrder = mongoTemplate.findOne(query, BookingOrder.class);

        if (bookingOrder != null) {
            LocalDateTime now = LocalDateTime.now();
            Map<String, Object> cancelInfo = new HashMap<>();
            cancelInfo.put("reason", "Hệ thống tự động hủy do nhà bán không xác nhận sau 1 giờ");
            cancelInfo.put("requestDate", now);
            cancelInfo.put("type", "system");

            Update update = new Update()
                    .set("order_status", BookingOrderStatus.CANCELED.getValue())
                    .set("updated_at", now)
                    .set("more_info.cancel_info", cancelInfo);

            mongoTemplate.updateFirst(query, update, BookingOrder.class);
            log.info("Đã tự động hủy đơn hàng thành công: {}", orderCode);
        } else {
            log.info("Không tìm thấy đơn hàng phù hợp hoặc đơn hàng đã được xử lý trước đó: {}", orderCode);
        }
    }
}

