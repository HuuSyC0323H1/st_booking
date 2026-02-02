package com.nv.bookingservice.service.order.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nv.bookingservice.api.forms.order.FileBookingOrderForm;
import com.nv.bookingservice.api.forms.ticket.CreateBookingForm;
import com.nv.bookingservice.api.view.ResponseObject;
import com.nv.bookingservice.api.view.order.BookingOrderPageView;
import com.nv.bookingservice.api.view.order.BookingOrderView;
import com.nv.bookingservice.api.forms.order.ConfirmBookingOrderForm;
import com.nv.bookingservice.api.view.order.MapBookingOrderView;
import com.nv.bookingservice.api.view.user.UsersInfoView;
import com.nv.bookingservice.infrastructure.config.ApplicationConfig;
import com.nv.bookingservice.infrastructure.constants.*;
import com.nv.bookingservice.infrastructure.exception.ResourceNotFound;
import com.nv.bookingservice.infrastructure.proxy.UserProxy;
import com.nv.bookingservice.infrastructure.rabbitmq.producer.SendFileTransferProducer;
import com.nv.bookingservice.model.document.BookingOrder;
import com.nv.bookingservice.model.document.FileBookingOrder;
import com.nv.bookingservice.repositories.nosql.BookingOrderRepository;
import com.nv.bookingservice.service.order.SysBookingOrderService;
import com.nv.bookingservice.utils.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.*;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SysBookingOrderServiceImpl implements SysBookingOrderService {

    private static final Logger log = LoggerFactory.getLogger(SysBookingOrderServiceImpl.class);

    private final BookingOrderRepository bookingOrderRepository;

    private final UserProxy userProxy;

    private final MongoTemplate mongoTemplate;

    private final ObjectMapper objectMapper;

    private final ModelMapper modelMapper;

    private final ApplicationConfig applicationConfig;

    private final SendFileTransferProducer sendFileTransferProducer;

    public BookingOrder findById(String orderId) throws ResourceNotFound {
        return bookingOrderRepository.findById(orderId).orElseThrow(() -> new ResourceNotFound(Message.NOT_FOUND));
    }

    @Override
    public Page<BookingOrderPageView> searchBookingOrder(String code,
                                                         Integer provinceId,
                                                         String startDate,
                                                         String endDate,
                                                         List<String> orderStatus,
                                                         String nameProduct,
                                                         Integer productPackageId,
                                                         String peopleOrder,
                                                         String phone,
                                                         String email,
                                                         Integer productType,
                                                         String channel,
                                                         List<Integer> paymentStatus,
                                                         Double minPrice,
                                                         Double maxPrice,
                                                         Pageable pageable) {
        log.info("searchBookingOrder: Call API searchBookingOrder Success!");
        Integer typeRole = SecurityUtils.getTypeRole();
        Query query = new Query();
        List<Criteria> rootCriteria = new ArrayList<>();
        if (!Constant.Account.ADMIN_INTERNAL_TOUR.equals(typeRole)) {
            String uuid = SecurityUtils.getUuidKeycloak();
            rootCriteria.add(Criteria.where("partner_code").is(uuid));
        }
        this.buildRootCriteria(rootCriteria, code, orderStatus, peopleOrder, phone, email, channel, paymentStatus, minPrice, maxPrice);
        this.buildElemCriteria(nameProduct, productPackageId, provinceId, productType, rootCriteria);
        if (!rootCriteria.isEmpty()) {
            query.addCriteria(
                    new Criteria().andOperator(
                            rootCriteria.toArray(new Criteria[0])
                    )
            );
        }
        query.with(
                PageRequest.of(
                        pageable.getPageNumber(),
                        pageable.getPageSize(),
                        Sort.by(Sort.Direction.DESC, "created_at")
                )
        );
        List<BookingOrder> data = mongoTemplate.find(query, BookingOrder.class);
        long total = mongoTemplate.count(Query.of(query).limit(-1).skip(-1), BookingOrder.class);
        Map<String, String> merchantNameMap = this.getMerchantNameMap(data);
        Map<String, MapBookingOrderView> mapBookingOrder = this.getMapBookingOrder(data);
        List<BookingOrderPageView> bookingOrders = data.stream()
                .map(order -> {
                    BookingOrderPageView bookingOrderPageView = new BookingOrderPageView();
                    bookingOrderPageView.setId(order.getId());
                    bookingOrderPageView.setOrderCode(order.getOrderCode());
                    bookingOrderPageView.setChannel(order.getChannel());
                    bookingOrderPageView.setCreatedAt(order.getCreatedAt());
                    bookingOrderPageView.setUpdatedAt(order.getUpdatedAt());
                    bookingOrderPageView.setOrderStatus(order.getOrderStatus());
                    bookingOrderPageView.setTotalPrice(order.getTotalPrice());
                    bookingOrderPageView.setPaymentStatus(order.getPaymentStatus());
                    String merchantName = merchantNameMap.getOrDefault(order.getPartnerCode(), null);
                    if (merchantName != null) {
                        bookingOrderPageView.setNameMerchant(merchantName);
                    }
                    MapBookingOrderView mapBookingOrderView = mapBookingOrder.getOrDefault(order.getOrderCode(), new MapBookingOrderView());
                    bookingOrderPageView.setPeopleOrder(mapBookingOrderView.getPeopleOrder());
                    bookingOrderPageView.setProductType(mapBookingOrderView.getProductType());
                    bookingOrderPageView.setPackageName(mapBookingOrderView.getPackageName());
                    return bookingOrderPageView;
                })
                .toList();
        return new PageImpl<>(bookingOrders, pageable, total);
    }

    private Map<String, String> getMerchantNameMap(List<BookingOrder> bookingOrders) {
        if (bookingOrders == null || bookingOrders.isEmpty()) {
            return Collections.emptyMap();
        }
        List<String> uuidAccounts = bookingOrders
                .stream()
                .map(BookingOrder::getPartnerCode)
                .toList();
        return userProxy.getUsers(uuidAccounts)
                .stream()
                .collect(Collectors.toMap(
                        UsersInfoView::getUuid,
                        UsersInfoView::getName,
                        (a, b) -> a
                ));
    }

    private Map<String, MapBookingOrderView> getMapBookingOrder(List<BookingOrder> data) {
        return data.stream()
                .filter(bo -> bo.getOrderCode() != null)
                .collect(Collectors.toMap(
                        BookingOrder::getOrderCode,
                        bookingOrder -> {
                            MapBookingOrderView view = new MapBookingOrderView();
                            Map<String, Object> moreInfo = bookingOrder.getMoreInfo();
                            if (moreInfo == null) {
                                return view;
                            }
                            Object customerObj = moreInfo.get("customer");
                            if (customerObj instanceof CreateBookingForm.Customer customer) {
                                String peopleOrder =
                                        (customer.getFirstName() + " " + customer.getLastName()).trim();
                                view.setPeopleOrder(peopleOrder);
                            }

                            Object ordersObj = moreInfo.get("orders");
                            List<CreateBookingForm.Order> orders = Collections.emptyList();
                            if (ordersObj != null) {
                                try {
                                    orders = objectMapper.convertValue(
                                            ordersObj,
                                            new TypeReference<List<CreateBookingForm.Order>>() {}
                                    );
                                } catch (IllegalArgumentException e) {
                                    log.warn("Cannot parse booking_order ={}", bookingOrder.getOrderCode());
                                }
                            }

                            if (!orders.isEmpty()) {
                                /* ===== productType (lấy 1 lần) ===== */
                                CreateBookingForm.Order firstOrder = orders.getFirst();
                                if (firstOrder.getProductType() != null) {
                                    view.setProductType(firstOrder.getProductType().getName());
                                }
                                /* ===== packageName (list) ===== */
                                List<String> packageNames =
                                        orders.stream()
                                                .map(CreateBookingForm.Order::getPackageName)
                                                .filter(Objects::nonNull)
                                                .toList();
                                view.setPackageName(packageNames);
                            }
                            return view;
                        },
                        (v1, v2) -> v1 // phòng duplicate orderCode
                ));

    }

//    private Map<String, PaymentLog> getPaymentStatusByOrderCode(List<BookingOrder> data) {
//        Map<String, PaymentLog> paymentStatusMap = this.getPaymentStatusByOrderCode(data);

//        List<String> orderCodes = data.stream()
//                .map(BookingOrder::getOrderCode)
//                .filter(Objects::nonNull)
//                .toList();
//        List<PaymentLog> paymentLogs = paymentLogRepository.findByOrderCodeIn(orderCodes);
//        return paymentLogs.stream()
//                .collect(Collectors.toMap(
//                        PaymentLog::getOrderCode,
//                        Function.identity(),
//                        (a, b) -> a
//                ));
//    }

    private void buildElemCriteria(String nameProduct,
                                   Integer productPackageId,
                                   Integer provinceId,
                                   Integer productType,
                                   List<Criteria> rootCriteria) {

        List<Criteria> orderElemCriteria = new ArrayList<>();

        // ===== order fields =====
        if (StringUtils.hasText(nameProduct)) {
            orderElemCriteria.add(
                    Criteria.where("productName").regex(nameProduct, "i")
            );
        }

        if (productPackageId != null) {
            orderElemCriteria.add(
                    Criteria.where("packageId").is(productPackageId)
            );
        }

        if (productType != null) {
            orderElemCriteria.add(
                    Criteria.where("productType._id").is(productType)
            );
        }

        // ===== locations.provinceId =====
        if (provinceId != null) {
            orderElemCriteria.add(
                    Criteria.where("locations")
                            .elemMatch(
                                    Criteria.where("provinceId").is(provinceId)
                            )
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


    private void buildRootCriteria(List<Criteria> rootCriteria,
                                   String code,
                                   List<String> orderStatus,
                                   String peopleOrder,
                                   String phone,
                                   String email,
                                   String channel,
                                   List<Integer> paymentStatus,
                                   Double minPrice,
                                   Double maxPrice) {
        if (StringUtils.hasText(code)) {
            rootCriteria.add(
                    Criteria.where("order_code")
                            .regex(code, "i")
            );
        }

        if (!CollectionUtils.isEmpty(orderStatus)) {
            rootCriteria.add(
                    Criteria.where("order_status").in(orderStatus)
            );
        }

        if (StringUtils.hasText(peopleOrder)) {
            rootCriteria.add(
                    new Criteria().orOperator(
                            Criteria.where("more_info.customer.firstName").regex(peopleOrder, "i"),
                            Criteria.where("more_info.customer.lastName").regex(peopleOrder, "i")
                    )
            );
        }

        if (StringUtils.hasText(phone)) {
            rootCriteria.add(
                    Criteria.where("more_info.customer.phone")
                            .regex(phone, "i")
            );
        }

        if (StringUtils.hasText(email)) {
            rootCriteria.add(
                    Criteria.where("more_info.customer.email")
                            .regex(email, "i")
            );
        }

        if (StringUtils.hasText(channel)) {
            rootCriteria.add(
                    Criteria.where("channel").is(channel)
            );
        }

        if (!CollectionUtils.isEmpty(paymentStatus)) {
            rootCriteria.add(
                    Criteria.where("payment_status").in(paymentStatus)
            );
        }

        if (minPrice != null || maxPrice != null) {
            Criteria priceCriteria = Criteria.where("total_price");
            if (minPrice != null) {
                priceCriteria = priceCriteria.gte(minPrice);
            }

            if (maxPrice != null) {
                priceCriteria = priceCriteria.lte(maxPrice);
            }
            rootCriteria.add(priceCriteria);
        }
    }

    @Override
    public BookingOrderView detailBookingOrder(String orderId) throws ResourceNotFound {
        BookingOrder bookingOrder = this.findById(orderId);
        BookingOrderView bookingOrderView = new BookingOrderView();
        modelMapper.map(bookingOrder, bookingOrderView);
        if (!CollectionUtils.isEmpty(bookingOrder.getFiles())) {
            Set<String> uuidAccounts = bookingOrder.getFiles().stream()
                    .map(FileBookingOrder::getUuidAccount)
                    .filter(StringUtils::hasText)
                    .collect(Collectors.toSet());
            List<String> uuidAccountList = new ArrayList<>(uuidAccounts);
            List<UsersInfoView> response = userProxy.getUsers(uuidAccountList);
            Map<String, String> nameMap = response.stream()
                    .filter(u -> StringUtils.hasText(u.getUuid()))
                    .collect(Collectors.toMap(
                            UsersInfoView::getUuid,
                            UsersInfoView::getName
                    ));

        }
        return bookingOrderView;
    }

    @Override
    public ResponseObject confirmBookingOrder(ConfirmBookingOrderForm request) throws ResourceNotFound {
        boolean checkTimeHours = this.ifAfter5PM();
        BookingOrder bookingOrder = this.findById(request.getId());
        List<CreateBookingForm.Order> orders = this.getOrders(bookingOrder);
        if (orders != null && !orders.isEmpty()) {
            CreateBookingForm.Order order = orders.getFirst();
            long productType = order.getProductType().getId();
            List<Long> idsTicket = this.listIdsTicket();
            if (idsTicket.contains(productType)) {
                bookingOrder.setServiceStatus(BookingOrderServiceStatus.WAITING_FOR_TICKET_ISSUANCE.getValue()); // Chờ xuất vé
                if (request.getFiles() != null && !request.getFiles().isEmpty()) {
                    bookingOrder.setProcess(ProcessEnum.WAIT_PROCESS_TICKET.getValue());
                    List<FileBookingOrder> pathFileTicket = this.transferPathFile(request.getFiles());
                    bookingOrder.setFiles(pathFileTicket);
                    // Không quá 5h chiều thì set là 1. Và Job chạy sẽ quét cái nào là 0 để chạy
                    if (!checkTimeHours) {
                        bookingOrder.setProcess(ProcessEnum.PROCESSED_TICKET.getValue());
                        bookingOrder.setServiceStatus(BookingOrderServiceStatus.TICKET_ISSUED.getValue()); // Đã xuất vé
                    }
                }
            } else {
                bookingOrder.setServiceStatus(BookingOrderServiceStatus.WAITING_FOR_DEPARTURE.getValue()); // Chờ khởi hành Tour
                bookingOrder.setProcess(ProcessEnum.WAIT_PROCESS_TOUR.getValue());
            }
            bookingOrder.setOrderStatus(BookingOrderStatus.CONFIRM.getValue());
            bookingOrderRepository.save(bookingOrder);
        }
        return new ResponseObject(ErrorCode.SUCCESS.toString(), ErrorCode.SUCCESS.toString(), true);
    }

    private List<CreateBookingForm.Order> getOrders(BookingOrder bookingOrder) {
        Map<String, Object> moreInfo = bookingOrder.getMoreInfo();
        Object ordersObj = moreInfo.get("orders");
        List<CreateBookingForm.Order> orders = Collections.emptyList();
        if (ordersObj != null) {
            try {
                orders = objectMapper.convertValue(
                        ordersObj,
                        new TypeReference<List<CreateBookingForm.Order>>() {}
                );
            } catch (IllegalArgumentException e) {
                log.warn("Cannot parse booking_order ={}", bookingOrder.getOrderCode());
            }
        }
        return orders;
    }

    private List<Long> listIdsTicket() {
        return List.of(1L, 6L);
    }

    private List<FileBookingOrder> transferPathFile(List<FileBookingOrderForm> request) {
        if (CollectionUtils.isEmpty(request)) {
            return List.of();
        }
        String bucketTmp = applicationConfig.getBucketTmp();
        String bucketService = applicationConfig.getBucketService();
        return request.stream()
                .map(file -> {
                    if (file == null) return null;
                    String url = file.getUrl();
                    if (StringUtils.hasText(url) && url.startsWith(bucketTmp + "/")) {
                        String path = url.substring(bucketTmp.length() + 1);
                        sendFileTransferProducer.sendToQueue(
                                path,
                                path,
                                bucketTmp,
                                bucketService
                        );
                        url = path; // update url cho object mới
                    }
                    FileBookingOrder entityFileBookingOrder = new FileBookingOrder();
                    entityFileBookingOrder.setUrl(url);
                    entityFileBookingOrder.setUuidAccount(file.getUuidAccount());
                    entityFileBookingOrder.setName(file.getName());
                    if (file.getCreatedAt() == null) {
                        entityFileBookingOrder.setCreatedAt(LocalDateTime.now());
                    } else {
                        entityFileBookingOrder.setCreatedAt(file.getCreatedAt());
                    }
                    return entityFileBookingOrder;
                })
                .toList();
    }

    private boolean ifAfter5PM() {
        LocalTime localTime = LocalTime.now();
        return localTime.isAfter(LocalTime.of(17, 0));
    }

}
