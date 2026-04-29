package com.nv.bookingservice.repositories.nosql;

import com.nv.bookingservice.api.forms.order.BookingOrderFilterForm;
import com.nv.bookingservice.api.view.DtoObject;
import com.nv.bookingservice.api.view.user.UsersInfoView;
import com.nv.bookingservice.infrastructure.constants.BookingOrderStatus;
import com.nv.bookingservice.infrastructure.constants.Constant;
import com.nv.bookingservice.infrastructure.constants.PaymentStatus;
import com.nv.bookingservice.infrastructure.proxy.UserProxy;
import com.nv.bookingservice.model.document.BookingOrder;
import com.nv.bookingservice.utils.DateUtils;
import com.nv.bookingservice.utils.SecurityUtils;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.bson.Document;
import org.springframework.data.domain.*;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationResults;
import org.springframework.data.mongodb.core.convert.MongoConverter;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Repository;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * @author Tieppv
 * @date 10/31/2025 - 5:19 AM
 * Description:
 */
@Repository
@RequiredArgsConstructor
@Slf4j
public class BookingRepositoryCustom {

    @Resource
    private MongoConverter mongoConverter;
    private final MongoTemplate mongoTemplate;
    private final UserProxy userProxy;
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

    public List<BookingOrder> getListPaidOrders(Long userId, Pageable pageable) {
        Criteria matchOrderCriteria = Criteria.where(ORDER_STATUS_FIELD)
                .is(BookingOrderStatus.CONFIRM.getValue())
                .and("user_id").is(userId);

        Aggregation aggregation = Aggregation.newAggregation(
                Aggregation.match(matchOrderCriteria),
                Aggregation.unwind("more_info.orders"),
                Aggregation.match(Criteria.where("more_info.orders.isRate").ne(false)),
                Aggregation.sort(Sort.Direction.DESC, "createdAt"),

                Aggregation.facet()
                        .and(
                                Aggregation.skip(pageable.getOffset()),
                                Aggregation.limit(pageable.getPageSize())
                        ).as("pagedData")
                        .and(
                                Aggregation.count().as("totalCount")
                        ).as("totalStats")
        );

        AggregationResults<Document> results = mongoTemplate.aggregate(aggregation, BookingOrder.class, Document.class);
        Document resultDoc = results.getUniqueMappedResult();

        List<Document> pagedData = (List<Document>) resultDoc.get("pagedData");

        if (pagedData != null && !pagedData.isEmpty()) {
            return pagedData.stream()
                    .map(doc -> mongoConverter.read(BookingOrder.class, doc))
                    .toList();
        }
        return new ArrayList<>();
    }

    public DtoObject<BookingOrder> getListBookingOrders(Integer typeRole, BookingOrderFilterForm form, Pageable pageable) {
        Query query = this.buildSearchQuery(typeRole, form);
        query.with(
                PageRequest.of(
                        pageable.getPageNumber(),
                        pageable.getPageSize(),
                        Sort.by(Sort.Direction.DESC, Constant.KeyAvailable.CREATED_AT)
                )
        );
        List<BookingOrder> data = mongoTemplate.find(query, BookingOrder.class);

        Query queryFind = Query.of(query).limit(-1).skip(-1);
        Long count = mongoTemplate.count(queryFind, BookingOrder.class);
        return DtoObject.<BookingOrder>builder().data(data).count(count).build();
    }

    public Query buildSearchQuery(Integer typeRole, BookingOrderFilterForm form) {
        Query query = new Query();
        List<Criteria> rootCriteria = new ArrayList<>();
        String uuid = SecurityUtils.getUuidKeycloak();
        if (StringUtils.hasText(uuid)) {
            if (Constant.Account.ADMIN_MERCHANT.equals(typeRole)) {
                List<UsersInfoView> usersInfoViews = userProxy.getUsers(List.of(uuid));
                if (!usersInfoViews.isEmpty()) {
                    UsersInfoView usersInfoView = usersInfoViews.getFirst();
                    rootCriteria.add(Criteria.where("partner_code").is(usersInfoView.getUuidMerchant()));
                }
            } else if (Constant.Account.STAFF_INTERNAL.equals(typeRole)) {
                rootCriteria.add(Criteria.where("uuid_account_staff").is(uuid));
            }
        }
        if (Boolean.TRUE.equals(form.getIsRequestPayment())) {
            rootCriteria.add(new Criteria().andOperator(Criteria.where("more_info.orders.productType.code").ne(Constant.ProductType.TICKET),
                    Criteria.where("more_info.orders.productType.code").ne(Constant.ProductType.SPA),
                    Criteria.where("payment_status").is(PaymentStatus.SUCCESS.getValue())));
        }
        this.buildRootCriteria(rootCriteria, form);
        this.buildElemCriteria(form, rootCriteria);
        if (!rootCriteria.isEmpty()) {
            query.addCriteria(
                    new Criteria().andOperator(
                            rootCriteria.toArray(new Criteria[0])
                    )
            );
        }
        return query;
    }

    private void buildRootCriteria(List<Criteria> rootCriteria, BookingOrderFilterForm form) {

        addSimpleFilters(rootCriteria, form);

        if (StringUtils.hasText(form.getPeopleOrder())) {
            String[] words = form.getPeopleOrder().trim().split("\\s+");

            for (String word : words) {
                rootCriteria.add(new Criteria().orOperator(
                        Criteria.where("more_info.customer.firstName").regex(word, "i"),
                        Criteria.where("more_info.customer.lastName").regex(word, "i")
                ));
            }
        }

        if (StringUtils.hasText(form.getPhone())) {
            rootCriteria.add(
                    Criteria.where("more_info.customer.phone")
                            .regex(form.getPhone(), "i")
            );
        }

        if (StringUtils.hasText(form.getEmail())) {
            rootCriteria.add(
                    Criteria.where("more_info.customer.email")
                            .regex(form.getEmail(), "i")
            );
        }

        if (StringUtils.hasText(form.getStartDate()) && StringUtils.hasText(form.getEndDate())) {
            LocalDateTime dayStart = DateUtils.formatToStartOfDay(form.getStartDate());
            LocalDateTime dayEnd = DateUtils.formatToEndOfDay(form.getEndDate());
            rootCriteria.add(
                    Criteria.where(Constant.KeyAvailable.CREATED_AT)
                            .gte(dayStart)
                            .lte(dayEnd)
            );
        } else if (StringUtils.hasText(form.getStartDate())) {
            // Chỉ có startDate
            LocalDateTime dayStart = DateUtils.formatToStartOfDay(form.getStartDate());
            rootCriteria.add(Criteria.where(Constant.KeyAvailable.CREATED_AT)
                    .gte(dayStart));
        } else if (StringUtils.hasText(form.getStartDate())) {
            // Chỉ có endDate
            LocalDateTime dayEnd = DateUtils.formatToEndOfDay(form.getStartDate());
            rootCriteria.add(Criteria.where(Constant.KeyAvailable.CREATED_AT)
                    .lte(dayEnd));
        }
    }

    private void addSimpleFilters(List<Criteria> rootCriteria, BookingOrderFilterForm form) {
        if (!CollectionUtils.isEmpty(form.getCode())) {
            if (form.getCode().size() == 1) {
                rootCriteria.add(
                        Criteria.where("order_code").regex(form.getCode().getFirst(), "i")
                );
            } else {
                rootCriteria.add(
                        Criteria.where("order_code").in(form.getCode())
                );
            }
        }

        if (StringUtils.hasText(form.getNameMerchant())) {
            rootCriteria.add(
                    Criteria.where("partner_code").is(form.getNameMerchant())
            );
        }
        if (StringUtils.hasText(form.getNameStaff())) {
            rootCriteria.add(
                    Criteria.where("uuid_account_staff").is(form.getNameStaff())
            );
        }

        if (!CollectionUtils.isEmpty(form.getOrderStatus())) {
            rootCriteria.add(
                    Criteria.where("order_status").in(form.getOrderStatus())
            );
        }

        if (StringUtils.hasText(form.getChannel())) {
            rootCriteria.add(
                    Criteria.where("channel").is(form.getChannel())
            );
        }

        if (!CollectionUtils.isEmpty(form.getPaymentStatus())) {
            rootCriteria.add(
                    Criteria.where("payment_status").in(form.getPaymentStatus())
            );
        }

        if (form.getMinPrice() != null || form.getMaxPrice() != null) {
            Criteria priceCriteria = Criteria.where("total_price");
            if (form.getMinPrice() != null) {
                priceCriteria = priceCriteria.gte(form.getMinPrice());
            }

            if (form.getMaxPrice() != null) {
                priceCriteria = priceCriteria.lte(form.getMaxPrice());
            }
            rootCriteria.add(priceCriteria);
        }
    }

    private void buildElemCriteria(BookingOrderFilterForm form, List<Criteria> rootCriteria) {

        List<Criteria> orderElemCriteria = new ArrayList<>();

        // ===== order fields =====
        if (StringUtils.hasText(form.getNameProduct())) {
            orderElemCriteria.add(
                    Criteria.where("productName").regex(form.getNameProduct(), "i")
            );
        }

        if (form.getProductPackageId() != null) {
            orderElemCriteria.add(
                    Criteria.where("packageId").is(form.getProductPackageId())
            );
        }

        if (form.getProductType() != null && !CollectionUtils.isEmpty(form.getProductType())) {
            orderElemCriteria.add(
                    Criteria.where("productType._id").in(form.getProductType())
            );
        }

        // ===== locations.provinceId =====
        if (StringUtils.hasText(form.getRegionId())) {
            orderElemCriteria.add(Criteria.where("locations.regionId").is(form.getRegionId())
            );
        }

        // ===== apply elemMatch orders =====
        if (!orderElemCriteria.isEmpty()) {
            rootCriteria.add(
                    Criteria.where("more_info.orders")
                            .elemMatch(
                                    new Criteria().andOperator(
                                            orderElemCriteria.toArray(new Criteria[0])
                                    )
                            )
            );
        }
    }
}
