package com.nv.bookingservice.repositories.nosql;

import com.nv.bookingservice.api.forms.order.BookingOrderFilterForm;
import com.nv.bookingservice.api.view.DtoObject;
import com.nv.bookingservice.api.view.user.UsersInfoView;
import com.nv.bookingservice.infrastructure.constants.BookingOrderStatus;
import com.nv.bookingservice.infrastructure.constants.Constant;
import com.nv.bookingservice.infrastructure.constants.ErrorCode;
import com.nv.bookingservice.infrastructure.constants.PaymentStatus;
import com.nv.bookingservice.infrastructure.exception.NVException;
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
import org.springframework.data.mongodb.core.aggregation.AggregationOperation;
import org.springframework.data.mongodb.core.aggregation.AggregationResults;
import org.springframework.data.mongodb.core.convert.MongoConverter;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Repository;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * @author Tieppv
 * @date 10/31/2025 - 5:19 AM
 *       Description:
 */
@Repository
@RequiredArgsConstructor
@Slf4j
public class BookingRepositoryCustom {

    @Resource
    private MongoConverter mongoConverter;
    private final MongoTemplate mongoTemplate;
    private final UserProxy userProxy;
    private static final String ORDER_STATUS_FIELD = Constant.KeyAvailable.ORDER_STATUS;

    public Page<BookingOrder> searchOrders(Long userId, String orderName, List<String> orderStatus, String orderType,
            Pageable pageable) {
        List<Criteria> criteriaList = new ArrayList<>();

        criteriaList.add(Criteria.where("user_id").is(userId));

        if (orderName != null && !orderName.isBlank()) {
            boolean isOrderCode = orderName.matches(".*\\d.*");

            if (isOrderCode) {
                criteriaList.add(
                        Criteria.where("order_code").regex(orderName, "i")
                );
            } else {
                criteriaList.add(
                        Criteria.where("$text")
                                .is(new Document("$search", orderName))
                );
            }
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
                Aggregation.match(new Criteria().orOperator(Criteria.where("more_info.orders.isRate").ne(false), Criteria.where("more_info.orders.isRate").isNull())),
                Aggregation.sort(Sort.Direction.DESC, "createdAt"),

                Aggregation.facet()
                        .and(
                                Aggregation.skip(pageable.getOffset()),
                                Aggregation.limit(pageable.getPageSize()))
                        .as("pagedData")
                        .and(
                                Aggregation.count().as("totalCount"))
                        .as("totalStats"));

        AggregationResults<Document> results = mongoTemplate.aggregate(aggregation, BookingOrder.class, Document.class);
        Document resultDoc = results.getUniqueMappedResult();

        return Optional.ofNullable(resultDoc)
                .map(doc -> doc.get("pagedData"))
                .filter(List.class::isInstance)
                .map(data -> (List<?>) data)
                .map(list -> list.stream()
                        .filter(Document.class::isInstance)
                        .map(d -> mongoConverter.read(BookingOrder.class, (Document) d))
                        .toList()
                )
                .orElseGet(ArrayList::new);
    }

    public DtoObject<BookingOrder> getListBookingOrdersV2(Integer typeRole, BookingOrderFilterForm form,
            Pageable pageable) {
        Aggregation aggregation = buildAggregationV2(typeRole, form, pageable);
        List<BookingOrder> data = mongoTemplate.aggregate(aggregation, "booking_orders", BookingOrder.class)
                .getMappedResults();
        long totalCount = getAggregationCount(typeRole, form);
        return DtoObject.<BookingOrder>builder().data(data).count(totalCount).build();
    }

    public List<AggregationOperation> buildSearchQuery(Integer typeRole, BookingOrderFilterForm form) {
        List<AggregationOperation> operations = new ArrayList<>();
        addCommonStages(operations, typeRole, form);
        return operations;
    }

    public Aggregation buildAggregationV2(Integer typeRole, BookingOrderFilterForm form, Pageable pageable) {
        List<AggregationOperation> operations = new ArrayList<>();
        addCommonStages(operations, typeRole, form);
        operations.add(Aggregation.sort(Sort.Direction.DESC, Constant.KeyAvailable.CREATED_AT));

        operations.add(Aggregation.skip((long) pageable.getPageNumber() * pageable.getPageSize()));
        operations.add(Aggregation.limit(pageable.getPageSize()));
        return Aggregation.newAggregation(operations);
    }

    private long getAggregationCount(Integer typeRole, BookingOrderFilterForm form) {
        List<AggregationOperation> operations = new ArrayList<>();

        // TÁI SỬ DỤNG LOGIC MATCH/LOOKUP (Bỏ phần skip/limit/sort)
        // Giả sử bạn tách logic filter chung ra hàm addCommonStages
        addCommonStages(operations, typeRole, form);

        // Thêm stage count vào cuối
        operations.add(Aggregation.count().as("total"));

        Aggregation countAgg = Aggregation.newAggregation(operations);
        Document countResult = mongoTemplate.aggregate(countAgg, "booking_orders", Document.class)
                .getUniqueMappedResult();

        return countResult != null ? countResult.getInteger("total").longValue() : 0L;
    }

    private void addCommonStages(List<AggregationOperation> operations, Integer typeRole, BookingOrderFilterForm form) {
        List<Criteria> rootCriteria = new ArrayList<>();

        if (Boolean.TRUE.equals(form.getIsRequestPayment())) {
            // Điều kiện payment status và loại sản phẩm
            rootCriteria.add(Criteria.where("more_info.orders.productType.code").nin(Constant.ProductType.TICKET,
                    Constant.ProductType.SPA));
            rootCriteria.add(new Criteria().orOperator(Criteria.where("payment_status").is(PaymentStatus.SUCCESS.getValue()),
                    new Criteria().andOperator(Criteria.where("cancel_deadline_expire").exists(true), Criteria.where("cancel_deadline_expire").is(true))
            ));
            if (StringUtils.hasText(form.getCheckInDate())) {
                LocalDate date = LocalDate.parse(form.getCheckInDate());

                LocalDateTime startOfDay = date.atStartOfDay();
                LocalDateTime endOfDay = date.atTime(LocalTime.MAX);
                rootCriteria.add(
                        Criteria.where("payment_date")
                                .gte(startOfDay)
                                .lte(endOfDay)
                );
            }
            rootCriteria.add(Criteria.where(Constant.KeyAvailable.ORDER_STATUS).nin(BookingOrderStatus.AWAIT_CONFIRM.getValue(), BookingOrderStatus.CANCELED.getValue()));
            buildRootCriteria(rootCriteria, typeRole, form);
            // Thực hiện match các điều kiện cơ bản trước cho nhẹ data
            operations.add(Aggregation.match(new Criteria().andOperator(rootCriteria.toArray(new Criteria[0]))));

            // 2. LEFT JOIN với collection booking_merchant
            operations.add(Aggregation.lookup(
                    "booking_orders_merchant", // Collection đích
                    Constant.KeyAvailable.ORDER_CODE, // Field của collection hiện tại (local field)
                    Constant.KeyAvailable.ORDER_CODE, // Field của collection booking_merchant (foreign field)
                    "matched_merchants" // Tên field tạm thời để chứa kết quả join
            ));

            // 3. Lọc những bản ghi KHÔNG có trong booking_merchant (mảng matched_merchants rỗng)
            operations.add(Aggregation.match(Criteria.where("matched_merchants").is(new ArrayList<>())));
        } else {
            // Nếu không phải RequestPayment thì chỉ match bình thường
            buildRootCriteria(rootCriteria, typeRole, form);
            if (!rootCriteria.isEmpty()) {
                operations.add(Aggregation.match(new Criteria().andOperator(rootCriteria.toArray(new Criteria[0]))));
            }
        }
    }

    private void buildRootCriteria(List<Criteria> rootCriteria, Integer typeRole, BookingOrderFilterForm form) {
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
        this.buildRootCriteria(rootCriteria, form);
        this.buildElemCriteria(form, rootCriteria);
    }

    private void buildRootCriteria(List<Criteria> rootCriteria, BookingOrderFilterForm form) {

        addSimpleFilters(rootCriteria, form);

        if (StringUtils.hasText(form.getPeopleOrder())) {
            String[] words = form.getPeopleOrder().trim().split("\\s+");

            for (String word : words) {
                rootCriteria.add(new Criteria().orOperator(
                        Criteria.where("more_info.customer.firstName").regex(word, "i"),
                        Criteria.where("more_info.customer.lastName").regex(word, "i")));
            }
        }

        if (StringUtils.hasText(form.getPhone())) {
            rootCriteria.add(
                    Criteria.where("more_info.customer.phone")
                            .is(form.getPhone()));
        }

        if (StringUtils.hasText(form.getEmail())) {
            rootCriteria.add(
                    Criteria.where("more_info.customer.email")
                            .is(form.getEmail()));
        }

        if (StringUtils.hasText(form.getStartDate()) && StringUtils.hasText(form.getEndDate())) {
            LocalDateTime dayStart = DateUtils.formatToStartOfDay(form.getStartDate());
            LocalDateTime dayEnd = DateUtils.formatToEndOfDay(form.getEndDate());
            rootCriteria.add(
                    Criteria.where(Constant.KeyAvailable.CREATED_AT)
                            .gte(dayStart)
                            .lte(dayEnd));
        } else if (StringUtils.hasText(form.getStartDate())) {
            // Chỉ có startDate
            LocalDateTime dayStart = DateUtils.formatToStartOfDay(form.getStartDate());
            rootCriteria.add(Criteria.where(Constant.KeyAvailable.CREATED_AT)
                    .gte(dayStart));
        } else if (StringUtils.hasText(form.getEndDate())) {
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
                        Criteria.where(Constant.KeyAvailable.ORDER_CODE).regex(form.getCode().getFirst(), "i"));
            } else {
                rootCriteria.add(
                        Criteria.where(Constant.KeyAvailable.ORDER_CODE).in(form.getCode()));
            }
        }

        if (StringUtils.hasText(form.getNameMerchant())) {
            List<String> merchants = List.of(form.getNameMerchant().split(","));
            rootCriteria.add(
                    Criteria.where("partner_code").in(merchants));
        }
        if (!CollectionUtils.isEmpty(form.getNameStaff())) {
            rootCriteria.add(
                    Criteria.where("uuid_account_staff").in(form.getNameStaff()));
        }

        if (!CollectionUtils.isEmpty(form.getOrderStatus())) {
            rootCriteria.add(
                    Criteria.where(Constant.KeyAvailable.ORDER_STATUS).in(form.getOrderStatus()));
        }

        if (StringUtils.hasText(form.getChannel())) {
            rootCriteria.add(
                    Criteria.where("channel").is(form.getChannel()));
        }

        if (!CollectionUtils.isEmpty(form.getPaymentStatus())) {
            rootCriteria.add(
                    Criteria.where("payment_status").in(form.getPaymentStatus()));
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
                    Criteria.where("productName").regex(form.getNameProduct(), "i"));
        }

        if (form.getProductPackageId() != null) {
            orderElemCriteria.add(
                    Criteria.where("packageId").is(form.getProductPackageId()));
        }

        if (form.getProductType() != null && !CollectionUtils.isEmpty(form.getProductType())) {
            orderElemCriteria.add(
                    Criteria.where("productType._id").in(form.getProductType()));
        }

        // ===== locations.provinceId =====
        if (StringUtils.hasText(form.getRegionId())) {
            List<String> regionIds = List.of(form.getRegionId().split(","));
            orderElemCriteria.add(new Criteria().orOperator(
                    Criteria.where("locations.regionId").in(regionIds),
                    Criteria.where("locations.idLocation").in(regionIds))
            );
        }

        // ===== apply elemMatch orders =====
        if (!orderElemCriteria.isEmpty()) {
            rootCriteria.add(
                    Criteria.where("more_info.orders")
                            .elemMatch(
                                    new Criteria().andOperator(
                                            orderElemCriteria.toArray(new Criteria[0]))));
        }
    }

    public void findBookingOrderMerchant(Query query, String code, String transactionCode, String startDate, String endDate, Integer status, String orderCode) {
        List<Criteria> rootCriteria = new ArrayList<>();

        if (status != null) {
            rootCriteria.add(
                    Criteria.where("status").is(status)
            );
        }

        if (StringUtils.hasText(code)) {
            rootCriteria.add(
                    Criteria.where("code")
                            .regex(code.trim(), "i")
            );
        }

        if (StringUtils.hasText(startDate) && StringUtils.hasText(endDate)) {
            LocalDateTime startUpdated = DateUtils.formatToStartOfDay(startDate);
            LocalDateTime endUpdated = DateUtils.formatToEndOfDay(endDate);
            if (startUpdated.isAfter(endUpdated) || startUpdated.isAfter(LocalDateTime.now())){
                throw new NVException(ErrorCode.INVALID_TIME);
            }

            query.addCriteria(
                    Criteria.where(Constant.KeyAvailable.UPDATE_AT)
                            .gte(startUpdated)
                            .lte(endUpdated)
            );
        }

        if (StringUtils.hasText(transactionCode)) {
            rootCriteria.add(
                    Criteria.where(Constant.KeyAvailable.TRANSACTION_CODE)
                            .is(transactionCode.trim())
            );
        }

        if (StringUtils.hasText(orderCode)) {
            rootCriteria.add(
                    Criteria.where(Constant.KeyAvailable.ORDER_CODE)
                            .regex(orderCode, "i")
            );
        }

        if (!rootCriteria.isEmpty()) {
            query.addCriteria(
                    new Criteria().andOperator(
                            rootCriteria.toArray(new Criteria[0])
                    )
            );
        }
    }
}
