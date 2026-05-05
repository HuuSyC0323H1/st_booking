package com.nv.bookingservice.infrastructure.schedule;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nv.bookingservice.api.forms.ticket.CreateBookingForm;
import com.nv.bookingservice.infrastructure.config.ApplicationConfig;
import com.nv.bookingservice.infrastructure.constants.BookingOrderStatus;
import com.nv.bookingservice.infrastructure.constants.BookingServiceStatus;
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
import org.springframework.data.redis.core.Cursor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ScanOptions;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Component
public class BookingOrderScan {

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
    @Resource
    private RedisTemplate<String, Object> redisTemplate;
    @Resource
    private ApplicationConfig applicationConfig;

    // Job quest đơn đã được xuất vé nhưng chưa gửi vé cho user
    @Scheduled(cron = "${cron.order.ticket}")
    public void scanOrderTicket() {
        log.info("Quét đơn hàng có vé nhưng chưa gửi cho khách hàng");
        Query query = new Query();
        query.addCriteria(new Criteria().andOperator(
                Criteria.where(Constant.KeyAvailable.ORDER_SERVICE).is(BookingServiceStatus.PENDING.getCode()),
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
            Update update = new Update().set(Constant.KeyAvailable.ORDER_SERVICE, BookingServiceStatus.IN_PROGRESS.getCode());

            mongoTemplate.updateMulti(updateQuery, update, BookingOrder.class);
        }

    }

    @Scheduled(cron = "${cron.order.confirm.expired}")
    public void orderConfirmExpired() {
        // Lấy key bị hết hạn
        String pattern = "AWAIT_CONFIRM:*";
        Set<String> keys = new HashSet<>();
        ScanOptions options = ScanOptions.scanOptions()
                .match(pattern)
                .count(100)
                .build();
        try (Cursor<byte[]> cursor = Objects.requireNonNull(redisTemplate.getConnectionFactory())
                .getConnection()
                .scan(options)) {

            while (cursor.hasNext()) {
                keys.add(new String(cursor.next()));
            }
        } catch (Exception e) {
            log.error("Lỗi khi scan redis keys", e);
        }

        for (String key : keys) {
            try {
                String orderCode = key.split(":")[1];
                log.info("Đang kiểm tra đơn hàng: {}", orderCode);
                String createdAtStr = (String) redisTemplate.opsForValue().get(key);

                if (createdAtStr != null) {
                    long createdAt = Long.parseLong(createdAtStr);
                    long now = System.currentTimeMillis();
                    long oneHourInMillis = 3600L * 1000L;

                    if ((now - createdAt) > oneHourInMillis) {
                        log.info("Đơn hàng {} đã tồn tại {} ms (> 1h). Đang hủy...", orderCode, (now - createdAt));
                        // Logic xử lý của bạn (ví dụ: kiểm tra DB xem đã thanh toán chưa)
                        handleAutoCancelOrder(orderCode);
                        redisTemplate.delete(key);
                    }
                }
            } catch (Exception e) {
                log.error("Lỗi xử lý key: {}", key, e);
            }
        }
    }

    @Scheduled(cron = "${cron.order.complete}")
    public void orderComplete() {
        String today = LocalDate.now().toString();
        Query query = new Query();
        query.addCriteria(new Criteria().andOperator(
                Criteria.where(Constant.KeyAvailable.ORDER_SERVICE).is(BookingServiceStatus.IN_PROGRESS.getCode()),
                Criteria.where(Constant.KeyAvailable.ORDER_STATUS).is(BookingOrderStatus.CONFIRM.getValue()),
                Criteria.where("more_info.orders.checkInDate").lte(today)
        ));
        Update update = new Update().set(Constant.KeyAvailable.ORDER_SERVICE, BookingServiceStatus.COMPLETED.getCode());
        mongoTemplate.updateMulti(query, update, BookingOrder.class);
    }

    private void handleAutoCancelOrder(String orderCode) {

        log.info("Tiến hành kiểm tra và tự động hủy đơn hàng: {}", orderCode);
        Query query = new Query();
        query.addCriteria(Criteria.where(Constant.KeyAvailable.ORDER_CODE).is(orderCode)
                .and(Constant.KeyAvailable.ORDER_STATUS).is(BookingOrderStatus.AWAIT_CONFIRM.getValue()));

        BookingOrder bookingOrder = mongoTemplate.findOne(query, BookingOrder.class);

        if (bookingOrder != null) {
            LocalDateTime now = LocalDateTime.now();
            Map<String, Object> cancelInfo = new HashMap<>();
            cancelInfo.put(Constant.KeyAvailable.REASON, applicationConfig.getReasonCancelOrder());
            cancelInfo.put(Constant.KeyAvailable.REQUEST_DATE, now);
            cancelInfo.put(Constant.KeyAvailable.TYPE, applicationConfig.getTypeCancelOrder());
            cancelInfo.put(Constant.KeyAvailable.ID_USER_REQUEST, applicationConfig.getUuidAccountAdminSystemPlatformEcommerce());

            Update update = new Update()
                    .set(Constant.KeyAvailable.ORDER_STATUS, BookingOrderStatus.CANCELED.getValue())
                    .set(Constant.KeyAvailable.UPDATE_AT, now)
                    .set("more_info.cancel_info", cancelInfo);

            mongoTemplate.updateFirst(query, update, BookingOrder.class);
            log.info("Đã tự động hủy đơn hàng thành công do Merchant chưa xác nhận: {}", orderCode);
        } else {
            log.info("Không tìm thấy đơn hàng phù hợp hoặc đơn hàng đã được xử lý trước đó: {}", orderCode);
        }
    }
}

