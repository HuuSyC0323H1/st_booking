package com.nv.bookingservice.infrastructure.schedule;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nv.bookingservice.api.forms.NotificationForm;
import com.nv.bookingservice.api.forms.ticket.CreateBookingForm;
import com.nv.bookingservice.infrastructure.constants.BookingOrderStatus;
import com.nv.bookingservice.infrastructure.constants.BookingServiceStatus;
import com.nv.bookingservice.infrastructure.constants.Constant;
import com.nv.bookingservice.infrastructure.constants.PaymentStatus;
import com.nv.bookingservice.model.MailTemplate;
import com.nv.bookingservice.model.document.BookingOrder;
import com.nv.bookingservice.model.document.BookingOrderMerchant;
import com.nv.bookingservice.repositories.MailTemplateRepository;
import com.nv.bookingservice.service.MailService;
import com.nv.bookingservice.service.NotificationService;
import com.nv.bookingservice.service.TicketBookingService;
import com.nv.bookingservice.service.order.SysBookingOrderService;
import com.nv.bookingservice.utils.Utils;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.mongodb.core.BulkOperations;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationOperation;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.scheduling.config.FixedRateTask;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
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
    private SysBookingOrderService sysBookingOrderService;

    @Resource
    private NotificationService notificationService;

    // Job quest đơn đã được xuất vé nhưng chưa gửi vé cho user
    @Scheduled(cron = "${cron.order.ticket}")
    public void scanOrderTicket() {
        log.info("Quét đơn hàng có vé nhưng chưa gửi cho khách hàng");
        Query query = new Query();
        query.addCriteria(new Criteria().andOperator(
                Criteria.where(Constant.KeyAvailable.ORDER_SERVICE).is(BookingServiceStatus.PENDING.getCode()),
                Criteria.where("more_info.orders.productType.code").in(List.of(Constant.ProductType.TICKET, List.of(Constant.ProductType.SPA))),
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

        List<BookingOrderMerchant> bookingOrderMerchants = new ArrayList<>();
        for (Map.Entry<String, List<BookingOrder>> entry : bookingOrderMap.entrySet()) {
            List<BookingOrder> bookingOrderList = entry.getValue();
            MailTemplate mailTemplate = mailTemplateRepository.findByCode("EXPORT_INFO");
            bookingOrderList.forEach(order -> {
                LocalDateTime now = LocalDateTime.now();
                mailService.sendMailPaymentOrder(mailTemplate, ticketBookingService.buildEmailProduct(order,
                        objectMapper.convertValue(order.getMoreInfo().get(Constant.KeyAvailable.ORDERS), new TypeReference<>() {}),false));

                BookingOrderMerchant bookingOrderMerchant = new BookingOrderMerchant();
                bookingOrderMerchant.setOrderCode(List.of(order.getOrderCode()));
                bookingOrderMerchant.setCode(Utils.generateOrderCode("TTNB"));
                bookingOrderMerchant.setPartnerCode(order.getPartnerCode());
                bookingOrderMerchant.setTotalPrice(order.getTotalPrice());
                bookingOrderMerchant.setTotalPriceUser(order.getPaymentAmount());
                bookingOrderMerchant.setTotalPriceMerchant(order.getTotalPrice());
                bookingOrderMerchant.setStatus(PaymentStatus.PENDING.getValue());
                bookingOrderMerchant.setCreatedAt(now);
                bookingOrderMerchant.setUpdatedAt(now);
                bookingOrderMerchants.add(bookingOrderMerchant);
            });

            List<String> ids = bookingOrderList.stream()
                    .map(BookingOrder::getId)
                    .toList();

            Query updateQuery = new Query(Criteria.where("_id").in(ids));
            Update update = new Update().set(Constant.KeyAvailable.ORDER_SERVICE, BookingServiceStatus.IN_PROGRESS.getCode());

            mongoTemplate.updateMulti(updateQuery, update, BookingOrder.class);
            mongoTemplate.save(bookingOrderMerchants);
        }
    }

    @Scheduled(cron = "${cron.order.cancel}")
    public void expireMerchantConfirmd() {
        LocalDate today = LocalDate.now();
        String todyFormat = today.toString();
        Query query = new Query();
        query.addCriteria(
                Criteria.where("more_info.orders.checkInDate").is(todyFormat)
                        .and("order_status").is("AWAIT_CONFIRM")
        );
        List<BookingOrder> bookingOrders = mongoTemplate.find(query, BookingOrder.class);
        log.info("bookingOrders {}",bookingOrders);

        if (bookingOrders.isEmpty()) {
            return;
        }
        String className = getClass().getSimpleName();
        String methodName = Thread.currentThread().getStackTrace()[2].getMethodName();
        String infoLog = className + " - " + methodName;
        log.info("infoLog {}",infoLog);
        for (BookingOrder bookingOrder : bookingOrders) {
            List<CreateBookingForm.Order> orders = objectMapper.convertValue(
                    bookingOrder.getMoreInfo().get(Constant.KeyAvailable.ORDERS),
                    new TypeReference<>() {}
            );

            boolean userPaid = PaymentStatus.SUCCESS.getValue().equals(bookingOrder.getPaymentStatus());
            if (userPaid) {
                bookingOrder.setPaymentStatus(PaymentStatus.AWAIT_REFUNDED.getValue());
                sysBookingOrderService.saveBookingOrderCustomer(bookingOrder, LocalDateTime.now());
            } else {
                bookingOrder.setPaymentStatus(PaymentStatus.NO_REFUND.getValue());
            }
            String reason ="Đơn hàng bị huỷ tự động do quá thời hạn xử lý";
            bookingOrder.setUpdatedAt(LocalDateTime.now());
            bookingOrder.setOrderStatus(BookingOrderStatus.CANCELED.getValue());
            Map<String, Object> moreInfo = bookingOrder.getMoreInfo();
            Map<String, Object> cancelInfo = new HashMap<>();
            cancelInfo.put(Constant.KeyAvailable.REASON, reason);
            cancelInfo.put(Constant.KeyAvailable.REQUEST_DATE, LocalDateTime.now());
            cancelInfo.put(Constant.KeyAvailable.TYPE, "SYSTEM");
            moreInfo.put("cancel_info", cancelInfo);
            bookingOrder.setMoreInfo(moreInfo);
            mongoTemplate.save(bookingOrder);
            if (bookingOrder.getPartnerCode() != null) {
                notificationService.sendExternalNotification(
                        NotificationForm.builder()
                                .type(Constant.NotificationTypeSystem.ADMIN)
                                .accounts(List.of(Map.of("uuid", bookingOrder.getPartnerCode())))
                                .orderCode(bookingOrder.getOrderCode())
                                .langCode("vi")
                                .info(infoLog)
                                .build()
                );
            }
            if (bookingOrder.getUserId() != null) {
                notificationService.sendExternalNotification(
                        NotificationForm.builder()
                                .type(Constant.NotificationTypeSystem.CLIENT)
                                .userId(bookingOrder.getUserId())
                                .orderCode(bookingOrder.getOrderCode())
                                .reason(reason)
                                .langCode("vi")
                                .info(infoLog)
                                .build()
                );
            }
            MailTemplate mailTemplate = mailTemplateRepository.findByCode("ADMIN_CANCEL");
            mailService.sendMailPaymentOrder(mailTemplate,
                    ticketBookingService.buildEmailProduct(bookingOrder, orders, false));

        }
    }

    // update đơn hàng TOUR đến ngày khởi hành
    // chuyển trạng thái chờ xuất hóa đơn

    // cập nhật đơn hàng đã quá hạn mức thanh toán hay chưa ?
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    @Scheduled(cron = "${cron.order.in.process}")
    public void orderInProcess() {
        String today = LocalDate.now().toString();
        Query query = new Query();
        query.addCriteria(new Criteria().andOperator(
                Criteria.where(Constant.KeyAvailable.ORDER_SERVICE).is(BookingServiceStatus.PENDING.getCode()),
                Criteria.where(Constant.KeyAvailable.ORDER_STATUS).is(BookingOrderStatus.CONFIRM.getValue()),
                Criteria.where(Constant.KeyAvailable.PAYMENT_STATUS).is(PaymentStatus.SUCCESS.getValue()),
                Criteria.where("more_info.orders.productType.code").nin(List.of(Constant.ProductType.TICKET, Constant.ProductType.SPA)),
                Criteria.where("more_info.orders.checkInDate").lte(today)
        ));
        Update update = new Update()
                .set(Constant.KeyAvailable.ORDER_SERVICE, BookingServiceStatus.IN_PROGRESS.getCode())
                .set(Constant.KeyAvailable.ORDER_STATUS, BookingOrderStatus.WAIT_EXPORT_INVOICED.getValue());
        mongoTemplate.updateMulti(query, update, BookingOrder.class);

        List<AggregationOperation> operations = new ArrayList<>();
        List<Criteria> rootCriteria = new ArrayList<>();
        rootCriteria.add(Criteria.where("more_info.orders.productType.code").nin(Constant.ProductType.TICKET,
                Constant.ProductType.SPA));
        rootCriteria.add(new Criteria().orOperator(Criteria.where("payment_status").is(PaymentStatus.SUCCESS.getValue()),
                Criteria.where("payment_merchant_expire").exists(false)
        ));

        operations.add(Aggregation.match(new Criteria().andOperator(rootCriteria.toArray(new Criteria[0]))));
        operations.add(Aggregation.lookup("booking_orders_merchant",
                Constant.KeyAvailable.ORDER_CODE,
                Constant.KeyAvailable.ORDER_CODE,
                "matched_merchants_orders"
        ));
        operations.add(Aggregation.match(Criteria.where("matched_merchants_orders").is(new ArrayList<>())));

        List<BookingOrder> data = mongoTemplate.aggregate(Aggregation.newAggregation(operations), "booking_orders", BookingOrder.class)
                .getMappedResults();
        LocalDateTime now = LocalDateTime.now();
        List<BookingOrder> bookingOrders = data.stream().peek(d -> {
            List<CreateBookingForm.Order> orders = objectMapper.convertValue(d.getMoreInfo().get(Constant.KeyAvailable.ORDERS), new TypeReference<>() {});
            orders.forEach(o -> {
                String checkInDate = o.getCheckInDate();
                Integer cancelDuration = o.getCancelDuration();
                String cancelUnit = o.getCancelUnit();

                LocalDate checkIn = LocalDate.parse(checkInDate, FORMATTER);

                LocalDateTime checkInDateTime = checkIn.atStartOfDay();
                LocalDateTime cancelDeadline = checkInDateTime;

                if ("DAY".equalsIgnoreCase(cancelUnit)) {
                    cancelDeadline = checkInDateTime.minusDays(cancelDuration);
                } else if ("HOUR".equalsIgnoreCase(cancelUnit)) {
                    cancelDeadline = checkInDateTime.minusHours(cancelDuration);
                }

                if (cancelDeadline.isBefore(now)) {
                    d.setCancelDeadlineExpire(true);
                }
            });
        }).toList();

        BulkOperations bulkOps = mongoTemplate.bulkOps(
                BulkOperations.BulkMode.UNORDERED,
                BookingOrder.class
        );

        for (BookingOrder bookingOrder : bookingOrders) {
            bulkOps.replaceOne(Query.query(Criteria.where("_id").is(bookingOrder.getId())), bookingOrder);
        }

        bulkOps.execute();
    }

    // tự động cập nhật đơn hàng
    // với vé sẽ hoàn thành hết kết thúc ngày sử dụng vé
    // với tour thì hết thời gian tour theo timeDay và timeNight
    @Scheduled(cron = "${cron.order.complete}")
    public void orderComplete() {
        String today = LocalDate.now().toString();
        Query query = new Query();
        query.addCriteria(Criteria.where(Constant.KeyAvailable.ORDER_SERVICE)
                .is(BookingServiceStatus.IN_PROGRESS.getCode()));

        List<BookingOrder> bookingOrders = mongoTemplate.find(query, BookingOrder.class);
        List<BookingOrder> orderComplete = bookingOrders.stream().filter(bo-> {
            List<CreateBookingForm.Order> orders = objectMapper.convertValue(bo.getMoreInfo().get(Constant.KeyAvailable.ORDERS), new TypeReference<>() {});
            Set<String> productTypes = orders.stream().map(o-> o.getProductType().getCode()).collect(Collectors.toSet());
            boolean hasOtherType = !productTypes.stream()
                    .allMatch(type -> type.equals("TICKET") || type.equals("SPA"));
            String checkInDate = orders.getFirst().getCheckInDate().formatted(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            if (hasOtherType && checkInDate.equals(today)) {
                return true;
            } else {
                Integer timeDay = orders.getFirst().getTimeDay();
                LocalDate checkIn = LocalDate.parse(checkInDate, DateTimeFormatter.ofPattern("yyyy-MM-dd"));
                LocalDate endDate = checkIn.plusDays(timeDay).minusDays(1);
                return endDate.isBefore(LocalDate.now().plusDays(1));
            }
        }).toList();

        orderComplete.forEach(oc -> oc.setServiceStatus(2));

        if (!orderComplete.isEmpty()) {
            BulkOperations bulkOps = mongoTemplate.bulkOps(BulkOperations.BulkMode.UNORDERED, BookingOrder.class);
            for (BookingOrder oc : orderComplete) {
                Query q = new Query(Criteria.where("_id").is(oc.getId()));
                Update u = new Update().set("service_status", 2);
                bulkOps.updateOne(q, u);
            }
            bulkOps.execute();
        }
    }
}

