package com.nv.bookingservice.infrastructure.schedule;

import com.mongodb.client.result.UpdateResult;
import com.nv.bookingservice.infrastructure.constants.BookingOrderServiceStatus;
import com.nv.bookingservice.infrastructure.constants.BookingOrderStatus;
import com.nv.bookingservice.infrastructure.constants.ProcessEnum;
import com.nv.bookingservice.model.document.BookingOrder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class BookingOrderScan {

    private final MongoTemplate mongoTemplate;

    // Job chạy các đơn hàng của loại Vé ở trạng thái Process là chờ chạy
//    @Scheduled(cron = "${cron.order.ticket}")
    public void scanOrderTicket() {
        Query query = new Query();
        query.addCriteria(
                Criteria.where("process").is(ProcessEnum.WAIT_PROCESS_TICKET.getValue())
        );

        Update update = new Update()
                .set("service_status", BookingOrderServiceStatus.TICKET_ISSUED.getValue())
                .set("order_status", BookingOrderStatus.WAIT_EXPORT_INVOICED.getValue())
                .set("process", ProcessEnum.PROCESSED_TICKET.getValue());
        UpdateResult result = mongoTemplate.updateMulti(
                query,
                update,
                BookingOrder.class
        );
        log.info("[PROCESS_SCAN_ORDER_TICKET] {} records", result.getModifiedCount());
    }


    // Job chạy các đơn hàng của loại Tour ở trạng thái Process là chờ chạy
//    @Scheduled(cron = "${cron.order.tour}")
    public void scanOrderTour() {
        String today = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE);
        Query query = new Query();
        query.addCriteria(
                Criteria.where("process").is(ProcessEnum.WAIT_PROCESS_TOUR.getValue())
                        .and("more_info.orders.checkInDate").is(today)
        );
        Update update = new Update()
                .set("service_status", BookingOrderServiceStatus.DEPARTED.getValue())
                .set("order_status", BookingOrderStatus.WAIT_EXPORT_INVOICED.getValue())
                .set("process", ProcessEnum.PROCESSED_TOUR.getValue());
        UpdateResult result = mongoTemplate.updateMulti(
                query,
                update,
                BookingOrder.class
        );
        log.info("[PROCESS_SCAN_ORDER_TOUR] {} records", result.getModifiedCount());
    }

    // CronJob để xử lý Tour và Vé nếu quá thời hạn thì sẽ chuyển trạng thái dịch vụ thành kết thúc
//    @Scheduled(cron = "${cron.order.expired}")
    public void scanBookingOrderExpired() {
        ZoneId zone = ZoneId.of("Asia/Ho_Chi_Minh");

        String yesterday = LocalDate.now(zone)
                .minusDays(1)
                .format(DateTimeFormatter.ISO_LOCAL_DATE);
        List<Integer> enumProcess = List.of(ProcessEnum.PROCESSED_TOUR.getValue(), ProcessEnum.PROCESSED_TICKET.getValue());
        Query query = new Query();
        query.addCriteria(
                Criteria.where("process").in(enumProcess)
                        .and("more_info.orders.checkInDate").is(yesterday)
        );
        Update update = new Update()
                .set("service_status", BookingOrderServiceStatus.END.getValue())
//                .set("order_status", BookingOrderStatus.WAIT_EXPORT_INVOICED.getValue())
                .set("process", ProcessEnum.END.getValue());
        UpdateResult result = mongoTemplate.updateMulti(
                query,
                update,
                BookingOrder.class
        );
        log.info("[PROCESS_SCAN_ORDER_TOUR_EXPIRED] {} records", result.getModifiedCount());
    }

}

