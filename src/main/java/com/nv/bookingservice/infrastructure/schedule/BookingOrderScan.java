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
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
public class BookingOrderScan {

    private final MongoTemplate mongoTemplate;
    private final MailService mailService;
    private final TicketBookingService ticketBookingService;

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final MailTemplateRepository mailTemplateRepository;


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
}

