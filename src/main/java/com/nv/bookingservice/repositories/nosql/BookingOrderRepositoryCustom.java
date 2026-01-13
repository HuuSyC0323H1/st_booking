package com.nv.bookingservice.repositories.nosql;

import com.mongodb.client.result.UpdateResult;
import com.nv.bookingservice.infrastructure.constants.BookingOrderStatus;
import com.nv.bookingservice.model.document.BookingOrder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.bson.Document;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationResults;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author Tieppv
 * @date 10/31/2025 - 5:19 AM
 * Description:
 */
@Repository
@RequiredArgsConstructor
@Slf4j
public class BookingOrderRepositoryCustom {
    private final MongoTemplate mongoTemplate;
    private static final String ORDER_STATUS_FIELD = "order_status";

    public Page<BookingOrder> searchOrders(Long userId, String orderName, List<String> orderStatus, String orderType, Pageable pageable) {
        List<Criteria> criteriaList = new ArrayList<>();

        criteriaList.add(Criteria.where("user_id").is(userId));

        if (orderName != null && !orderName.isBlank()) {
            Criteria criteria = new Criteria().orOperator(Criteria.where("order_name").regex(orderName, "i"),
                    Criteria.where("more_info.orders.productName").regex(orderName, "i"));
            criteriaList.add(criteria);
        }

        if (orderStatus != null && !orderStatus.isEmpty()) {
            criteriaList.add(Criteria.where(ORDER_STATUS_FIELD).in(orderStatus));
        }

        if (orderType != null && !orderType.isBlank()) {
            criteriaList.add(Criteria.where("order_type").is(orderType));
        }

        Criteria criteria = new Criteria();
        criteria.andOperator(criteriaList.toArray(new Criteria[0]));

        Query query = new Query(criteria);
        long total = mongoTemplate.count(query, BookingOrder.class);

        query.with(Sort.by(Sort.Direction.DESC, "createdAt"));
        query.with(pageable);
        List<BookingOrder> orders = mongoTemplate.find(query, BookingOrder.class);

        return new PageImpl<>(orders, pageable, total);
    }

    public void completePaidOrders(LocalDateTime date) {
        String checkInDateStr = date.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));

        Query query = new Query();

        query.addCriteria(
                Criteria.where(ORDER_STATUS_FIELD)
                        .is(BookingOrderStatus.PAID.getValue())
        );

        query.addCriteria(
                Criteria.where("more_info.checkInDate").lt(checkInDateStr)
        );

        Update update = new Update();
        update.set(ORDER_STATUS_FIELD, BookingOrderStatus.COMPLETED.getValue());

        UpdateResult result = mongoTemplate.updateMulti(query, update, BookingOrder.class);

        log.info("Updated Completed Order: {}", result.getModifiedCount());
    }

    public List<Long> getListPaidOrders(Long userId, Pageable pageable) {
        Criteria matchOrderCriteria = Criteria.where(ORDER_STATUS_FIELD)
                .is(BookingOrderStatus.COMPLETED.getValue())
                .and("user_id").is(userId);

        Aggregation aggregation = Aggregation.newAggregation(
                Aggregation.match(matchOrderCriteria),
                Aggregation.unwind("more_info.orders"),
                Aggregation.match(Criteria.where("more_info.orders.is_rate").ne(true)),
                Aggregation.sort(Sort.Direction.DESC, "createdAt"),
                Aggregation.facet()
                        .and(
                                Aggregation.skip(pageable.getOffset()),
                                Aggregation.limit(pageable.getPageSize()),
                                Aggregation.project()
                                        .and("more_info.orders.productId").as("targetId")
                        ).as("pagedData")
                        .and(
                                Aggregation.count().as("totalCount")
                        ).as("totalStats")
        );

        AggregationResults<Document> results = mongoTemplate.aggregate(aggregation, BookingOrder.class, Document.class);
        Document resultDoc = results.getUniqueMappedResult();
        List<Document> pagedData = (List<Document>) resultDoc.get("pagedData");

        if (pagedData == null || pagedData.isEmpty()) {
            return Collections.emptyList();
        }

        return pagedData.stream()
                .map(doc -> {
                    Object id = doc.get("targetId");
                    if (id instanceof Integer) {
                        return ((Integer) id).longValue();
                    }
                    return (Long) id;
                })
                .collect(Collectors.toList());
    }
}
