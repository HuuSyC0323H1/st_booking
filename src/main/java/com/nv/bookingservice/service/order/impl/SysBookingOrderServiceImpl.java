package com.nv.bookingservice.service.order.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nv.bookingservice.api.forms.RefundRequestForm;
import com.nv.bookingservice.api.forms.dto.CellDto;
import com.nv.bookingservice.api.forms.dto.ObjectPriceDto;
import com.nv.bookingservice.api.forms.order.*;
import com.nv.bookingservice.api.forms.ticket.CreateBookingForm;
import com.nv.bookingservice.api.view.DtoObject;
import com.nv.bookingservice.api.view.ResponseObject;
import com.nv.bookingservice.api.view.order.BookingOrderPageView;
import com.nv.bookingservice.api.view.order.BookingOrderView;
import com.nv.bookingservice.api.view.order.FileBookingOrderView;
import com.nv.bookingservice.api.view.order.MapBookingOrderView;
import com.nv.bookingservice.api.view.product.PackageSurchargeView;
import com.nv.bookingservice.api.view.product.ProductTypeView;
import com.nv.bookingservice.api.view.user.MerchantRes;
import com.nv.bookingservice.api.view.user.UserInfo;
import com.nv.bookingservice.api.view.user.UsersInfoView;
import com.nv.bookingservice.infrastructure.config.ApplicationConfig;
import com.nv.bookingservice.infrastructure.constants.*;
import com.nv.bookingservice.infrastructure.exception.NVException;
import com.nv.bookingservice.infrastructure.exception.ResourceNotFound;
import com.nv.bookingservice.infrastructure.proxy.UserProxy;
import com.nv.bookingservice.infrastructure.rabbitmq.producer.SendFileTransferProducer;
import com.nv.bookingservice.model.MailTemplate;
import com.nv.bookingservice.model.MessageTemplate;
import com.nv.bookingservice.model.Province;
import com.nv.bookingservice.model.document.*;
import com.nv.bookingservice.model.product.Product;
import com.nv.bookingservice.model.product.ProductLocation;
import com.nv.bookingservice.repositories.*;
import com.nv.bookingservice.repositories.PaymentTransactionRepository;
import com.nv.bookingservice.repositories.nosql.*;
import com.nv.bookingservice.repositories.product.ContentRepository;
import com.nv.bookingservice.repositories.product.ProductPackageProgramRepository;
import com.nv.bookingservice.repositories.product.ProductRepository;
import com.nv.bookingservice.service.BookingCommandService;
import com.nv.bookingservice.service.MailService;
import com.nv.bookingservice.service.MailTemplateService;
import com.nv.bookingservice.service.order.SysBookingOrderService;
import com.nv.bookingservice.utils.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.dhatim.fastexcel.Workbook;
import org.dhatim.fastexcel.Worksheet;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationOperation;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Slf4j
@Service
@RequiredArgsConstructor
@SuppressWarnings({"java:S3011", "java:S1854", "java:S107"})
public class SysBookingOrderServiceImpl implements SysBookingOrderService {

    private final UserProxy userProxy;
    private final MongoTemplate mongoTemplate;
    private final ModelMapper modelMapper;
    private final ApplicationConfig applicationConfig;
    private final SendFileTransferProducer sendFileTransferProducer;

    private final MailService mailService;
    private final MailTemplateService mailTemplateService;

    private final InvoiceRepository invoiceRepository;
    private final ProductRepository productRepository;
    private final ContentRepository contentRepository;
    private final RegionRepository regionRepository;
    private final ProvinceRepository provinceRepository;
    private final MailTemplateRepository mailTemplateRepository;
    private final BookingRepositoryCustom bookingRepositoryCustom;

    private final ObjectMapper objectMapper;
    private final MessageTemplateRepository messageTemplateRepository;
    private final BookingOrderMerchantRepository bookingOrderMerchantRepository;
    private final RefundRequestRepository refundRequestRepository;
    private final BookingOrderRepository bookingOrderRepository;
    private final ProductPackageProgramRepository productPackageProgramRepository;
    private final PaymentLogRepository paymentLogRepository;
    private final PaymentTransactionRepository paymentTransactionRepository;
    private final BookingCommandService bookingCommandService;

    public BookingOrder findById(String orderId) throws ResourceNotFound {
        return bookingOrderRepository.findById(orderId).orElseThrow(() -> new ResourceNotFound(Message.NOT_FOUND));
    }

    @Override
    public Page<BookingOrderPageView> searchBookingOrder(List<String> code,
                                                         String regionId,
                                                         String startDate,
                                                         String endDate,
                                                         List<String> orderStatus,
                                                         String nameProduct,
                                                         Integer productPackageId,
                                                         String peopleOrder,
                                                         String phone,
                                                         String email,
                                                         List<Integer> productType,
                                                         String channel,
                                                         List<Integer> paymentStatus,
                                                         Double minPrice,
                                                         Double maxPrice,
                                                         String nameMerchant,
                                                         String nameStaff,
                                                         Boolean isRequestPayment,
                                                         String checkInDate,
                                                         Pageable pageable) {
        log.info("searchBookingOrder: Call API searchBookingOrder Success!");
        Integer typeRole = SecurityUtils.getTypeRole();
        boolean isAdminMerchant = Constant.Account.ADMIN_MERCHANT.equals(typeRole);
        boolean isStaffInternal = Constant.Account.STAFF_INTERNAL.equals(typeRole);
        List<String> staffs = new ArrayList<>();
        if (StringUtils.hasText(nameStaff)) staffs.add(nameStaff);
        if (isStaffInternal) {
            String uuidStaff = SecurityUtils.getUuidKeycloak();
            staffs.add(uuidStaff);
        }
        BookingOrderFilterForm form = BookingOrderFilterForm.builder().code(code).regionId(regionId).startDate(startDate).endDate(endDate).orderStatus(orderStatus)
                .nameProduct(nameProduct).productPackageId(productPackageId).peopleOrder(peopleOrder).phone(phone).email(email).productType(productType).channel(channel)
                .paymentStatus(paymentStatus).minPrice(minPrice).maxPrice(maxPrice).nameMerchant(nameMerchant).nameStaff(staffs).isRequestPayment(isRequestPayment)
                .checkInDate(checkInDate)
                .build();
        DtoObject<BookingOrder> dtoObject = bookingRepositoryCustom.getListBookingOrdersV2(typeRole, form, pageable);
        List<BookingOrder> data = dtoObject.getData();
        long total = dtoObject.getCount();
        Map<String, String> merchantNameMap =
                (!isAdminMerchant && !isStaffInternal)
                        ? this.getMerchantNameMap(data, TypeInfo.GET_NAME_MERCHANT.getValue())
                        : Collections.emptyMap();

        Map<String, String> userNameMap =
                (!isAdminMerchant)
                        ? this.getUserNameMap(data, TypeInfo.GET_USER_NAME.getValue())
                        : Collections.emptyMap();
        Map<String, MapBookingOrderView> mapBookingOrder = this.getMapBookingOrder(data);
        List<BookingOrderPageView> bookingOrders = data.stream()
                .map(order -> {
                    BookingOrderPageView bookingOrderPageView = new BookingOrderPageView();
                    bookingOrderPageView.setId(order.getId());
                    bookingOrderPageView.setOrderCode(order.getOrderCode());
                    bookingOrderPageView.setChannel(order.getChannel());
                    bookingOrderPageView.setCreatedAt(order.getCreatedAt());
                    bookingOrderPageView.setUpdatedAt(order.getUpdatedAt());
                    List<CreateBookingForm.Order> orders = objectMapper.convertValue(order.getMoreInfo().get(Constant.KeyAvailable.ORDERS), new TypeReference<>() {});
                    bookingOrderPageView.setCheckInDate(orders.getFirst().getHour() + " " + orders.getFirst().getCheckInDate());
                    bookingOrderPageView.setOrderStatus(order.getOrderStatus());
                    if (order.getOrderStatus().equals(BookingOrderStatus.CANCELED.getValue())) {
                        Map<String, Object> cancelInfo =  objectMapper.convertValue(order.getMoreInfo().get(Constant.KeyAvailable.CANCEL_INFO), new TypeReference<>() {});
                        String type = (String) cancelInfo.get("type");
                        switch (type) {
                            case Constant.KeyAvailable.ADMIN -> bookingOrderPageView.setOrderStatus("CANCEL_ADMIN");
                            case Constant.KeyAvailable.CUSTOMER -> bookingOrderPageView.setOrderStatus("CANCEL_CUSTOMER");
                            default -> bookingOrderPageView.setOrderStatus("CANCEL_SYSTEM");
                        }
                    }
                    bookingOrderPageView.setTotalPrice(order.getTotalPrice());
                    bookingOrderPageView.setPaymentStatus(order.getPaymentStatus());
                    if (!isAdminMerchant) {
                        if (!isStaffInternal) {
                            String merchantName = merchantNameMap.getOrDefault(order.getPartnerCode(), null);
                            bookingOrderPageView.setNameMerchant(merchantName);
                        }
                        String userName = userNameMap.getOrDefault(order.getUuidAccountStaff(), null);
                        bookingOrderPageView.setUserName(userName);
                    }
                    MapBookingOrderView mapBookingOrderView = mapBookingOrder.get(order.getOrderCode());
                    if (mapBookingOrderView != null) {
                        bookingOrderPageView.setPeopleOrder(mapBookingOrderView.getPeopleOrder());
                        bookingOrderPageView.setProductType(mapBookingOrderView.getProductType());
                        bookingOrderPageView.setPackageName(mapBookingOrderView.getPackageName());
                        bookingOrderPageView.setProvinceName(ObjectUtils.isEmpty(mapBookingOrderView.getProvinceName()) ? null : mapBookingOrderView.getProvinceName().getFirst());
                    }
                    bookingOrderPageView.setPaymentTime("");
                    if (order.getPaymentStatus() != null && !order.getPaymentStatus().equals(PaymentStatus.PENDING.getValue())) {
                        PaymentLog paymentLog = paymentLogRepository.findByOrders(order.getOrderCode());
                        if (paymentLog != null) {
                            PaymentTransaction transaction = paymentTransactionRepository.findFirstByOrderCodeAndOrderTypeOrderByOrderCreateDesc(paymentLog.getOrderCode(), order.getOrderType());
                            if (transaction != null) {
                                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm yyyy-MM-dd");
                                String timePaymentString = Instant.ofEpochSecond(transaction.getOrderCreate())
                                        .atZone(ZoneId.systemDefault())
                                        .toLocalDateTime()
                                        .format(formatter);
                                bookingOrderPageView.setPaymentTime(timePaymentString);
                            }
                        }
                    }
                    return bookingOrderPageView;
                })
                .toList();
        return new PageImpl<>(bookingOrders, pageable, total);
    }

    public Map<String, String> getMerchantNameMap(List<BookingOrder> bookingOrders, Integer typeInfo) {
        List<UsersInfoView> users = this.getUsersByUuidAccount(bookingOrders, typeInfo);
        Map<String, String> result = HashMap.newHashMap(users.size());
        for (UsersInfoView user : users) {
            result.put(user.getUuidMerchant(), user.getName());
        }
        return result;
    }

    private Map<String, String> getUserNameMap(List<BookingOrder> bookingOrders, Integer typeInfo) {
        List<UsersInfoView> users = this.getUsersByUuidAccount(bookingOrders, typeInfo);
        Map<String, String> result = HashMap.newHashMap(users.size());
        for (UsersInfoView user : users) {
            result.put(user.getUuid(), user.getUserName());
        }
        return result;
    }

    private List<UsersInfoView> getUsersByUuidAccount(List<BookingOrder> bookingOrders, Integer typeInfo) {
        if (bookingOrders == null || bookingOrders.isEmpty()) {
            return Collections.emptyList();
        }
        Set<String> merchantNames = new HashSet<>();
        Set<String> userNames = new HashSet<>();
        for (BookingOrder order : bookingOrders) {
            merchantNames.add(order.getPartnerCode());
            userNames.add(order.getUuidAccountStaff());
        }
        List<UsersInfoView> users = Collections.emptyList();
        if (TypeInfo.GET_NAME_MERCHANT.getValue().equals(typeInfo)) {
            users = userProxy.getMerchantStructureUsersInfoView(new ArrayList<>(merchantNames));
        } else if (TypeInfo.GET_USER_NAME.getValue().equals(typeInfo)) {
            users = userProxy.getUsers(new ArrayList<>(userNames));
        }
        return users;
    }


    private Map<String, MapBookingOrderView> getMapBookingOrder(List<BookingOrder> data) {
        Map<String, MapBookingOrderView> result = HashMap.newHashMap(data.size());
        Map<String, List<CreateBookingForm.Order>> longListMap = new HashMap<>();

        List<Long> productIds = extractProductIds(data, longListMap);
        List<Product> products = productRepository.findByIds(productIds);

        Set<String> locationIds = extractLocationIds(products);
        List<Content> contents = contentRepository.findAllById(locationIds);

        Set<String> regionIds = extractRegionIds(contents);
        Set<String> regionIdF = products.stream()
                .filter(p -> p.getLocations() != null)
                .flatMap(p -> p.getLocations().stream())
                .filter(l -> Boolean.TRUE.equals(l.getIsPlace()))
                .map(ProductLocation::getIdLocation)
                .collect(Collectors.toSet());
        Set<String> regionId = new HashSet<>();
        regionId.addAll(regionIds);
        regionId.addAll(regionIdF);
        List<Region> regions = regionRepository.findAllById(regionId);

        Map<Long, Province> provinceMap = buildProvinceMap(regions);

        Map<String, Content> contentMap = toContentMap(contents);
        Map<String, Region> regionMap = toRegionMap(regions);

        Map<Long, Province> provinceMaps = buildProductProvinceMap(products, contentMap, regionMap, provinceMap);

        for (BookingOrder bookingOrder : data) {
            MapBookingOrderView view = this.handleBookingOrder(bookingOrder, longListMap, provinceMaps);
            result.put(bookingOrder.getOrderCode(), view);
        }
        return result;
    }

    private List<Long> extractProductIds(List<BookingOrder> data, Map<String, List<CreateBookingForm.Order>> longListMap) {
        Map<String, List<CreateBookingForm.Order>> map = data.stream()
                .collect(Collectors.toMap(
                        BookingOrder::getId,
                        d -> {
                            Object orders = d.getMoreInfo().get(Constant.KeyAvailable.ORDERS);
                            if (orders == null) return Collections.emptyList();

                            return objectMapper.convertValue(orders, new TypeReference<>() {});
                        }
                ));

        longListMap.putAll(map);
        return data.stream()
                .flatMap(d -> {
                    Object orders = d.getMoreInfo().get(Constant.KeyAvailable.ORDERS);
                    if (orders == null) return Stream.empty();

                    return objectMapper.convertValue(
                            orders,
                            new TypeReference<List<CreateBookingForm.Order>>() {}
                    ).stream();
                })
                .map(CreateBookingForm.Order::getProductId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
    }

    private Set<String> extractLocationIds(List<Product> products) {
        return products.stream()
                .filter(p -> p.getLocations() != null)
                .flatMap(p -> p.getLocations().stream())
                .filter(l -> Boolean.FALSE.equals(l.getIsPlace()))
                .map(ProductLocation::getIdLocation)
                .collect(Collectors.toSet());
    }

    private Set<String> extractRegionIds(List<Content> contents) {
        return contents.stream()
                .filter(c -> c.getRegion() != null)
                .flatMap(c -> c.getRegion().stream())
                .collect(Collectors.toSet());
    }
    private Map<Long, Province> buildProvinceMap(List<Region> regions) {
        Set<Long> provinceIds = regions.stream()
                .map(Region::getMappingLocation)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        List<Province> provinces = provinceRepository.findAllById(provinceIds);

        return provinces.stream()
                .collect(Collectors.toMap(Province::getId, Function.identity()));
    }

    private Map<String, Content> toContentMap(List<Content> contents) {
        return contents.stream()
                .collect(Collectors.toMap(Content::getId, Function.identity()));
    }

    private Map<String, Region> toRegionMap(List<Region> regions) {
        return regions.stream()
                .collect(Collectors.toMap(Region::getId, Function.identity()));
    }

    private Map<Long, Province> buildProductProvinceMap(
            List<Product> products,
            Map<String, Content> contentMap,
            Map<String, Region> regionMap,
            Map<Long, Province> provinceMap
    ) {

        return products.stream()
                .map(product -> {
                    Province province = resolveProvince(product, contentMap, regionMap, provinceMap);
                    return (province != null) ? Map.entry(product.getId(), province) : null;
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
    }

    private Province resolveProvince(Product product, Map<String, Content> contentMap, Map<String, Region> regionMap, Map<Long, Province> provinceMap) {
        if (product.getLocations() == null) return null;

        for (ProductLocation loc : product.getLocations()) {
            if (Boolean.TRUE.equals(loc.getIsPlace())) {
                Region region = regionMap.get(loc.getIdLocation());
                Long provinceId = region.getMappingLocation();
                if (provinceId != null) {
                    return provinceMap.get(provinceId);
                }
            } else {
                Content content = contentMap.get(loc.getIdLocation());
                if (content == null || content.getRegion() == null) continue;

                for (String regionId : content.getRegion()) {
                    Region region = regionMap.get(regionId);
                    if (region == null) continue;

                    Long provinceId = region.getMappingLocation();
                    if (provinceId != null) {
                        return provinceMap.get(provinceId);
                    }
                }
            }
        }
        return null;
    }

    private MapBookingOrderView handleBookingOrder(BookingOrder bookingOrder, Map<String, List<CreateBookingForm.Order>> longListMap, Map<Long, Province> provinceMaps) {
        MapBookingOrderView view = new MapBookingOrderView();
        Map<String, Object> moreInfo = bookingOrder.getMoreInfo();
        if (moreInfo == null) {
            return view;
        }
        // customer
        Object customerObj = moreInfo.get(Constant.KeyAvailable.CUSTOMER_KEY);
        if (customerObj instanceof CreateBookingForm.Customer customer) {
            view.setPeopleOrder(
                    (customer.getFirstName() + " " + customer.getLastName()).trim()
            );
        }

        List<CreateBookingForm.Order> orders;
        if (longListMap == null) {
            orders = objectMapper.convertValue(moreInfo.get(Constant.KeyAvailable.ORDERS), new TypeReference<>() {});
        } else {
            orders = longListMap.get(bookingOrder.getId());
        }
        CreateBookingForm.Order first = orders.getFirst();
        if (first.getProductType() != null) {
            view.setProductType(first.getProductType().getName());
        }
        List<String> packageNames = new ArrayList<>();
        for (CreateBookingForm.Order o : orders) {
            if (o.getPackageName() != null) {
                packageNames.add(o.getPackageName());
            }
        }
        view.setPackageName(packageNames);

        if (provinceMaps != null) {
            Province province = provinceMaps.get(first.getProductId());
            if (province != null) {
                List<String> provinceNames = view.getProvinceName() == null || view.getProvinceName().isEmpty() ? new ArrayList<>() : view.getProvinceName();
                provinceNames.add(province.getName());
                view.setProvinceName(provinceNames);
            }
        }
        return view;
    }

    @Override
    public BookingOrderView detailBookingOrder(String orderId) throws ResourceNotFound {
        log.info("detailBookingOrder: Call API detailBookingOrder Success {}!", orderId);
        BookingOrder bookingOrder = this.findById(orderId);
        BookingOrderView bookingOrderView = new BookingOrderView();
        modelMapper.map(bookingOrder, bookingOrderView);
        Map<String, Object> moreInfoData = bookingOrder.getMoreInfo();
        if (moreInfoData != null && moreInfoData.containsKey(Constant.KeyAvailable.ORDERS)) {
            List<CreateBookingForm.Order> orders = objectMapper.convertValue(moreInfoData.get(Constant.KeyAvailable.ORDERS), new TypeReference<>() {});
            CreateBookingForm.Customer customerInfo = objectMapper.convertValue(moreInfoData.get(Constant.KeyAvailable.CUSTOMER_KEY), new TypeReference<>() {});
            List<CreateBookingForm.Coupon> couponInfo = objectMapper.convertValue(moreInfoData.get(Constant.KeyAvailable.COUPONS), new TypeReference<>() {});
            Map<String, Object> cancelInfoRaw = objectMapper.convertValue(moreInfoData.get(Constant.KeyAvailable.CANCEL_INFO), new TypeReference<>() {});

            Map<String, Object> moreInfo = new HashMap<>();
            if (!orders.isEmpty()) {
                CreateBookingForm.Order firstOrder = orders.getFirst();
                moreInfo.put("productId", firstOrder.getProductId());
                moreInfo.put("productName", firstOrder.getProductName());
                moreInfo.put("productType", firstOrder.getProductType());
                moreInfo.put("checkInDate", firstOrder.getCheckInDate());
                moreInfo.put("timeNight", firstOrder.getTimeNight());
                moreInfo.put("timeDay", firstOrder.getTimeDay());
            }
            List<Map<String, Object>> dataCustomerTicket = new ArrayList<>();
            moreInfo.put("dataTicket", buildTicketSummaries(bookingOrder, orders, dataCustomerTicket, !List.of(Constant.ProductType.TICKET, Constant.ProductType.SPA).contains(orders.getFirst().getProductType().getCode())));
            moreInfo.put("dataCustomerTicket", dataCustomerTicket);
            moreInfo.put("locationName", getPrimaryLocationName(orders));

            if (cancelInfoRaw != null) {
                moreInfo.put(Constant.KeyAvailable.CANCEL_INFO, enrichCancelInfo(cancelInfoRaw));
            }
            moreInfo.put("customer", customerInfo);
            moreInfo.put("coupons", couponInfo);
            bookingOrderView.setMoreInfo(moreInfo);
        }
        bookingOrderView.setDiscountAmount(bookingOrder.getTotalPrice().compareTo(bookingOrder.getPaymentAmount()) < 0 ? BigDecimal.ZERO : bookingOrder.getTotalPrice().subtract(bookingOrder.getPaymentAmount()));
        if (bookingOrder.getServiceStatus() != null) {
            BookingServiceStatus serviceStatus = BookingServiceStatus.fromValue(bookingOrder.getServiceStatus());
            bookingOrderView.setServiceStatus(serviceStatus != null ? serviceStatus.getCode() : 0);
        } else {
            bookingOrderView.setServiceStatus(0);
        }
        if (StringUtils.hasText(bookingOrder.getPartnerCode())) {
            MerchantRes usersInfoView = Optional.ofNullable(
                            userProxy.getMerchantByUUid(List.of(bookingOrder.getPartnerCode()))
                    ).orElse(Collections.emptyList())
                    .stream()
                    .findFirst()
                    .orElse(null);
            bookingOrderView.setNameMerchant(usersInfoView != null ? usersInfoView.getName() : null);
        }
        if (!CollectionUtils.isEmpty(bookingOrder.getFiles())) {
            List<FileBookingOrderView> filesView = this.mapFileBookingOrder(bookingOrder.getFiles());
            bookingOrderView.setFiles(filesView);
        }
        if (!CollectionUtils.isEmpty(bookingOrder.getAttachFileUrls())) {
            bookingOrderView.setAttachFileUrls(bookingOrder.getAttachFileUrls().stream().map(at-> {
                if (at.startsWith("/")) at = at.substring(1);
                return at;
            }).toList());
        }
        BookingOrderMerchant bookingOrderMerchantView = bookingOrderMerchantRepository.findByOrderCode(bookingOrder.getOrderCode());
        Invoice invoice = invoiceRepository.findByOrderCode(bookingOrder.getOrderCode());
        bookingOrderView.setBookingMerchant(bookingOrderMerchantView);
        bookingOrderView.setInvoice(invoice);

        if (bookingOrder.getPaymentStatus().equals(PaymentStatus.AWAIT_REFUNDED.getValue())
                || bookingOrder.getPaymentStatus().equals(PaymentStatus.REFUNDED.getValue())) {
            Map<String, Object> cancelInfo = objectMapper.convertValue(
                    bookingOrder.getMoreInfo().getOrDefault("cancel_info", Collections.emptyMap()),
                    new TypeReference<>() {}
            );
            RefundRequest refundRequest = refundRequestRepository.findByOrderCode(bookingOrder.getOrderCode());
            if (refundRequest != null) {
                cancelInfo.put("refundAmount", refundRequest.getRefundAmount());
                cancelInfo.put("bankName", refundRequest.getRefundBankName());
                cancelInfo.put("refundBankBranch", refundRequest.getRefundBankBranch());
                cancelInfo.put("refundBankAccountNumber", refundRequest.getRefundBankAccountNumber());
                cancelInfo.put("refundBankAccountName", refundRequest.getRefundBankAccountName());
                cancelInfo.put("createdAt", refundRequest.getCreatedAt());
                cancelInfo.put("createdBy", refundRequest.getCreatedBy());
            }
            bookingOrderView.getMoreInfo().put("cancel_info", cancelInfo);
        }

        return bookingOrderView;
    }

    private List<Map<String, Object>> buildTicketSummaries(BookingOrder bookingOrder, List<CreateBookingForm.Order> orders, List<Map<String, Object>> dataCustomerTickets, boolean check) {
        return orders.stream().map(order -> {
            Map<String, Integer> ticketSummaryMap = new LinkedHashMap<>();
            if (!CollectionUtils.isEmpty(order.getTickets())) {
                order.getTickets().forEach(ticket -> {
                    int qty = (ticket.getQuantity() != null ? ticket.getQuantity() : 1);
                    ticketSummaryMap.put(ticket.getClassify(), ticketSummaryMap.getOrDefault(ticket.getClassify(), 0) + qty);
                });
                if (Boolean.TRUE.equals(check)) {
                    Map<Long, List<CreateBookingForm.Ticket>> grouped = order.getTickets().stream()
                            .collect(Collectors.groupingBy(CreateBookingForm.Ticket::getIdClassify));

                    Map<String, List<Map<String, Object>>> result = new HashMap<>();

                    List<RefundRequestForm.PackageRefund> packageRefundList = List.of();
                    if (bookingOrder.getPaymentStatus().equals(PaymentStatus.AWAIT_REFUNDED.getValue())
                            || bookingOrder.getPaymentStatus().equals(PaymentStatus.REFUNDED.getValue())) {
                        RefundRequest refundRequest = refundRequestRepository.findByOrderCode(bookingOrder.getOrderCode());
                        if (refundRequest != null) {
                            Map<String, Object> refundMoreInfo = refundRequest.getMoreInfo();
                            packageRefundList = objectMapper.convertValue(refundMoreInfo.get("packageRefundList"), new TypeReference<>() {});
                        }
                    }

                    for (List<CreateBookingForm.Ticket> tickets : grouped.values()) {
                        String classify = tickets.getFirst().getClassify();

                        List<RefundRequestForm.PackageRefund> finalPackageRefundList = packageRefundList;
                        List<Map<String, Object>> customers = tickets.stream()
                                .map(ticket -> {
                                    Map<String, Object> customer = new HashMap<>();
                                    customer.put("name", ticket.getFirstName() + " " + ticket.getLastName());
                                    customer.put("dateOfBirth", ticket.getDateOfBirth());
                                    customer.put("hasRefundRequest", Boolean.FALSE);
                                    if ((bookingOrder.getPaymentStatus().equals(PaymentStatus.AWAIT_REFUNDED.getValue())
                                            || bookingOrder.getPaymentStatus().equals(PaymentStatus.REFUNDED.getValue()))
                                            && checkMemberRefund(finalPackageRefundList, order.getPackageId(), ticket.getDateOfBirth())) {
                                        customer.put("hasRefundRequest", Boolean.TRUE);
                                    }
                                    return customer;
                                })
                                .toList();

                        result.put(classify, customers);
                    }
                    for (Map.Entry<String, List<Map<String, Object>>> entry : result.entrySet()) {
                        Map<String, Object> dataCustomerTicket = new LinkedHashMap<>();
                        dataCustomerTicket.put("classify", entry.getKey());
                        dataCustomerTicket.put("members", entry.getValue());
                        dataCustomerTickets.add(dataCustomerTicket);
                    }
                }
            }

            String quantityTicketsText = ticketSummaryMap.entrySet().stream()
                    .map(entry -> String.format("%s (x%02d)", entry.getKey(), entry.getValue()))
                    .collect(Collectors.joining(" - "));

            String surchargeText = order.getSurcharges().stream()
                    .map(PackageSurchargeView.SurchargeChildView::getName)
                    .collect(Collectors.joining(", "));

            Map<String, Object> ticketData = new HashMap<>();
            ticketData.put("packageId", order.getPackageId());
            ticketData.put("packageName", order.getPackageName());
            ticketData.put("packageCode", order.getPackageCode());
            ticketData.put("quantityTicketsText", quantityTicketsText);
            ticketData.put("surchargeText", surchargeText);
            return ticketData;
        }).toList();
    }

    private String getPrimaryLocationName(List<CreateBookingForm.Order> orders) {
        Set<String> locationNames = orders.stream()
                .flatMap(p -> p.getLocations().stream())
                .map(loc -> Boolean.TRUE.equals(loc.getIsPlace()) ? loc.getName() : loc.getRegionName())
                .collect(Collectors.toSet());

        return locationNames.stream().findFirst().orElse(null);
    }

    private Map<String, Object> enrichCancelInfo(Map<String, Object> cancelInfo) {
        String type = String.valueOf(cancelInfo.get(Constant.KeyAvailable.TYPE));
        String uuid = String.valueOf(cancelInfo.get(Constant.KeyAvailable.ID_USER_REQUEST)) ;
        String nameUserRequest = "Khách hàng";

        if (type != null && uuid != null) {
            try {
                switch (type) {
                    case Constant.KeyAvailable.ADMIN -> {
                        List<UsersInfoView> usersInfo = userProxy.getUsers(List.of(uuid));
                        if (!CollectionUtils.isEmpty(usersInfo) && usersInfo.getFirst() != null) {
                            nameUserRequest = usersInfo.getFirst().getFullName();
                        }
                    }
                    case "CUSTOMER" -> {
                        List<UserInfo> userInfos = userProxy.getUserId(List.of(Long.valueOf(uuid)));
                        if (!CollectionUtils.isEmpty(userInfos) && userInfos.getFirst() != null) {
                            nameUserRequest = userInfos.getFirst().getFullname();
                        }
                    }
                    default -> log.warn("Unsupported type: {}", type);
                }
            } catch (Exception e) {
                log.error("Failed to get user info for cancellation: {}", e.getMessage());
            }
        }

        cancelInfo.put("nameUserRequest", nameUserRequest);
        return cancelInfo;
    }

    @Override
    @Transactional
    public ResponseObject confirmBookingOrder(ConfirmBookingOrderForm request) throws ResourceNotFound {
        Integer typeRole = SecurityUtils.getTypeRole();
        if (typeRole == null) {
            throw new NVException(ErrorCode.SC_UNAUTHORIZED.toString());
        }
        BookingOrder bookingOrder = this.findById(request.getId());
        if (bookingOrder.getPaymentStatus() == null || bookingOrder.getPaymentStatus() == 0) {
            throw new NVException(ErrorCode.CANNOT_CONFIRM_UNPAID_ORDER);
        }
        List<CreateBookingForm.Order> orders = objectMapper.convertValue(bookingOrder.getMoreInfo().get(Constant.KeyAvailable.ORDERS), new TypeReference<>() {});
        String checkInDate = orders.getFirst().getCheckInDate();
        if (ObjectUtils.isEmpty(orders)) {
            return new ResponseObject(true, null, ErrorCode.ERRORS.toString(), ErrorCode.ORDER_DATA_NOT_FOUND.toString(), null, "true");
        } else if (LocalDate.now().isAfter(LocalDate.parse(checkInDate, DateTimeFormatter.ofPattern(Constant.KeyAvailable.YYYY_MM_DD)))) {
            throw new NVException(ErrorCode.BOOKING_CONFIRMATION_EXPIRED);
        }
        boolean checkTimeHours = this.ifAfter5PM();
        List<String> productType = orders.stream().filter(o -> o.getProductType().getCode().equals(Constant.ProductType.TICKET) || o.getProductType().getCode().equals(Constant.ProductType.SPA))
                .map(o -> o.getProductType().getCode()).toList();
        boolean isStaffInternal = Constant.Account.STAFF_INTERNAL.equals(typeRole);
        boolean isMerchant = Constant.Account.ADMIN_MERCHANT.equals(typeRole);
        boolean isAdminInternal = Constant.Account.ADMIN_INTERNAL_TOUR.equals(typeRole);
        permissionConfirmOrder(isStaffInternal, isMerchant, isAdminInternal, checkTimeHours, request, bookingOrder, productType, checkInDate);
        bookingOrder.setUpdatedAt(LocalDateTime.now());

        bookingOrderRepository.save(bookingOrder);
        return new ResponseObject(true, null, ErrorCode.SUCCESS.toString(), ErrorCode.SUCCESS.toString(), null, "true");
    }

    private void permissionConfirmOrder(boolean isStaffInternal, boolean isMerchant, boolean isAdminInternal, boolean checkTimeHours,
                                        ConfirmBookingOrderForm request, BookingOrder bookingOrder,  List<String> productType, String checkInDate) {
        if (isMerchant) {
            permissionMerchantConfirmOrder(bookingOrder, request, productType, checkTimeHours, checkInDate);
        } else if (isStaffInternal) {
            this.saveBookingOrderInvoice(bookingOrder, request);
        } else if (Boolean.TRUE.equals(isAdminInternal)) {
            permissionAdminConfirmOrder(bookingOrder, request);
        }
    }

    private void permissionMerchantConfirmOrder(BookingOrder bookingOrder, ConfirmBookingOrderForm request, List<String> productType,
                                                boolean checkTimeHours, String checkInDate) {
        bookingOrder.setServiceStatus(BookingServiceStatus.PENDING.getCode());
        bookingOrder.setOrderStatus(BookingOrderStatus.CONFIRM.getValue());
        if (ObjectUtils.isNotEmpty(productType) && request.getFiles() != null && !request.getFiles().isEmpty()) {
            List<FileBookingOrder> pathFileTicket = this.transferPathFile(request.getFiles());
            bookingOrder.setFiles(pathFileTicket);

            // trước 5h chiều thì gửi vé cho user. sau 5h chiều thì để 0h 1 phút ngày hôm sau gửi vé cho user
            if (!checkTimeHours) {
                this.saveBookingOrderMerchant(bookingOrder);
                bookingOrder.setOrderStatus(BookingOrderStatus.WAIT_EXPORT_INVOICED.getValue());
            }
        }

        if (LocalDate.now().isEqual(LocalDate.parse(checkInDate, DateTimeFormatter.ofPattern(Constant.KeyAvailable.YYYY_MM_DD)))) {
            bookingOrder.setServiceStatus(BookingServiceStatus.IN_PROGRESS.getCode());
        }
    }

    private void permissionAdminConfirmOrder(BookingOrder bookingOrder, ConfirmBookingOrderForm request) {
        if (!bookingOrder.getOrderStatus().equals(BookingOrderStatus.AWAIT_CONFIRM.getValue())) {
            if (!StringUtils.hasText(request.getUuidAccountStaff())) {
                throw new NVException(ErrorCode.CANNOT_CONFIRM_ORDER_MISS_STAFF_INFO);
            }
            bookingOrder.setUuidAccountStaff(request.getUuidAccountStaff());
        } else {
            throw new NVException(ErrorCode.CANNOT_CONFIRM_ORDER_WHEN_MERCHANT_CONFIRM_YET);
        }
    }

    private List<FileBookingOrder> transferPathFile(List<FileBookingOrderForm> request) {
        if (CollectionUtils.isEmpty(request)) {
            return List.of();
        }

        String bucketTmp = applicationConfig.getBucketTmp();
        String bucketService = applicationConfig.getBucketService();
        return request.stream().map(file -> {
            if (file == null) return null;
            String url = file.getUrl();
            URI uri = URI.create(url);
            url = uri.getPath();
            if (url.startsWith("/")) {
                url = url.substring(1);
            }
            StringUtilCustom.validateSizeFile(url, file.getSize());

            if (StringUtils.hasText(url) && url.startsWith(bucketTmp + "/")) {
                String path = url.substring(bucketTmp.length() + 1);

                sendFileTransferProducer.sendToQueue(path, path, bucketTmp, bucketService);
                log.info("vào trong tmp");
                url = path; // update url cho object mới
            } else if (url.startsWith(bucketService + "/")) {
                url = Utils.deletePrefixImagesOrVideo(url);
                log.info("vào trong service");
            }

            log.info("url {}", url);

            FileBookingOrder entityFileBookingOrder = new FileBookingOrder();
            entityFileBookingOrder.setUrl(url);
            entityFileBookingOrder.setSize(file.getSize());
            entityFileBookingOrder.setUuidAccount(file.getUuidAccount());
            entityFileBookingOrder.setName(file.getName());
            entityFileBookingOrder.setCanDelete(Boolean.FALSE);
            if (file.getCreatedAt() == null) {
                entityFileBookingOrder.setCreatedAt(LocalDateTime.now());
            } else {
                entityFileBookingOrder.setCreatedAt(file.getCreatedAt());
            }
            return entityFileBookingOrder;
        }).toList();
    }

    private boolean ifAfter5PM() {
        LocalTime localTime = LocalTime.now();
        return localTime.isAfter(LocalTime.of(17, 0));
    }

    private List<FileBookingOrderView> mapFileBookingOrder(List<FileBookingOrder> bookingOrder) {
        Set<String> uuidAccounts = bookingOrder.stream()
                .map(FileBookingOrder::getUuidAccount)
                .filter(StringUtils::hasText)
                .collect(Collectors.toSet());
        List<UsersInfoView> response = userProxy.getUsers(new ArrayList<>(uuidAccounts));
        Map<String, String> nameMap = response.stream()
                .filter(u -> StringUtils.hasText(u.getUuid()))
                .collect(Collectors.toMap(
                        UsersInfoView::getUuid,
                        UsersInfoView::getFullName
                ));
        return bookingOrder
                .stream()
                .map(files -> {
                    FileBookingOrderView fileBookingOrderView = new FileBookingOrderView();
                    fileBookingOrderView.setUrl(applicationConfig.getBucketService() + "/" + files.getUrl());
                    fileBookingOrderView.setName(files.getName());
                    fileBookingOrderView.setSize(files.getSize());
                    fileBookingOrderView.setUuidAccount(files.getUuidAccount());
                    LocalDateTime vnLocal = files.getCreatedAt()
                            .atOffset(ZoneOffset.UTC)
                            .atZoneSameInstant(ZoneId.of("Asia/Ho_Chi_Minh"))
                            .toLocalDateTime();
                    fileBookingOrderView.setCreatedAt(vnLocal);
                    fileBookingOrderView.setNameUpload(nameMap.getOrDefault(files.getUuidAccount(), ""));
                    fileBookingOrderView.setCanDelete(files.getCanDelete() != null ? files.getCanDelete() : Boolean.FALSE);
                    return fileBookingOrderView;
                })
                .toList();
    }

    private void saveBookingOrderMerchant(BookingOrder bookingOrder) {
        boolean existedBookingOrderMerchant = bookingOrderMerchantRepository.existsByOrderCode(bookingOrder.getOrderCode());
        if (!existedBookingOrderMerchant) {
            LocalDateTime now = LocalDateTime.now();
            BookingOrderMerchant bookingOrderMerchant = new BookingOrderMerchant();
            bookingOrderMerchant.setCode(Utils.generateOrderCode("TTNB"));
            bookingOrderMerchant.setOrderCode(List.of(bookingOrder.getOrderCode()));
            bookingOrderMerchant.setPartnerCode(bookingOrder.getPartnerCode());
            bookingOrderMerchant.setTotalPrice(bookingOrder.getTotalPrice());
            bookingOrderMerchant.setTotalPriceUser(bookingOrder.getPaymentAmount());
            bookingOrderMerchant.setTotalPriceMerchant(bookingOrder.getTotalPrice());
            bookingOrderMerchant.setStatus(PaymentStatus.PENDING.getValue());
            bookingOrderMerchant.setCreatedAt(now);
            bookingOrderMerchant.setUpdatedAt(now);
            bookingOrderMerchantRepository.save(bookingOrderMerchant);
        }
    }

    private void fetchAllOrdersAndWrite(Worksheet sheet,
                                        int rowIndex,
                                        boolean isAdminMerchant,
                                        boolean isStaffInternal,
                                        Map<String, String> mapMerchantName,
                                        Map<String, String> mapUserName,
                                        List<AggregationOperation> operations) {
        int page = 0;
        while (true) {
            Pageable pageable = PageRequest.of(page, 400);
            operations.add(Aggregation.skip((long) pageable.getPageNumber() * pageable.getPageSize()));
            operations.add(Aggregation.limit(pageable.getPageSize()));
            Aggregation aggregation = Aggregation.newAggregation(operations);

            List<BookingOrder> batch = mongoTemplate.aggregate(aggregation, "booking_orders", BookingOrder.class).getMappedResults();
            if (batch.isEmpty()) break;

            this.setUserNameMapAndNameMerchantMap(batch, isAdminMerchant, isStaffInternal, mapMerchantName, mapUserName);
            for (BookingOrder item : batch) {
                writeRow(sheet, rowIndex++, item, mapMerchantName, mapUserName, isAdminMerchant, isStaffInternal);
            }
            page++;
        }
    }

    @Override
    public ResponseEntity<byte[]> exportExcel(BookingOrderExportForm request) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Integer typeRole = SecurityUtils.getTypeRole();
        BookingOrderModeExcel mode = BookingOrderModeExcel.parseMode(request.getMode());
        Map<String, String> mapMerchantName = new HashMap<>();
        Map<String, String> mapUserName = new HashMap<>();
        boolean isAdminMerchant = Constant.Account.ADMIN_MERCHANT.equals(typeRole);
        boolean isStaffInternal = Constant.Account.STAFF_INTERNAL.equals(typeRole);

        String fileName = "Danh_sach_don_hang_" + LocalDateTime.now().getSecond();
        String encodedFilename = URLEncoder.encode(fileName.toUpperCase(Locale.ROOT) + ".xlsx", StandardCharsets.UTF_8);

        try (Workbook workbook = new Workbook(out, "Booking Orders", "1.0")) {
            Worksheet sheet = workbook.newWorksheet(fileName);
            CellDto cellDto = CellDto.builder()
                    .title1("Mã DH").title2("Người đặt hàng").title3("Thời gian đặt hàng").title4("Loại dịch vụ")
                    .title5("Dịch vụ sử dụng").title6("Nguồn").title7("Tỉnh/TP").title8("Tổng tiền").title9("Trạng thái thanh toán")
                    .title10("Trạng thái đơn hàng").titleMerchant("Nhà cung cấp").titleStaff("Nhân viên").build();
            Utils.writeHeader(sheet, 0, cellDto, isAdminMerchant, isStaffInternal);
            int rowIndex = 1;

            switch (mode) {
                case SELECTED -> {
                    List<String> selectedIds = request.getSelectedId();
                    if (selectedIds == null || selectedIds.isEmpty()) {
                        fetchAllOrdersAndWrite(sheet, rowIndex, isAdminMerchant, isStaffInternal, mapMerchantName, mapUserName, new ArrayList<>());
                    } else {
                        Query query = new Query(Criteria.where("_id").in(selectedIds));
                        List<BookingOrder> orders =
                                mongoTemplate.find(query, BookingOrder.class);
                        this.setUserNameMapAndNameMerchantMap(orders, isAdminMerchant, isStaffInternal, mapMerchantName, mapUserName);
                        for (BookingOrder item : orders) {
                            writeRow(sheet, rowIndex++, item, mapMerchantName, mapUserName, isAdminMerchant, isStaffInternal);
                        }
                    }
                }

                case FILTER -> {
                    BookingOrderFilterForm params = request.getFilters();
                    if (params != null  && this.isComplete(request)) {
                        log.info("vào ko null");
                        List<AggregationOperation> operations = bookingRepositoryCustom.buildSearchQuery(
                                typeRole, params);
                        fetchAllOrdersAndWrite(sheet, rowIndex, isAdminMerchant, isStaffInternal, mapMerchantName, mapUserName, operations);
                    } else {
                        fetchAllOrdersAndWrite(sheet, rowIndex, isAdminMerchant, isStaffInternal, mapMerchantName, mapUserName, new ArrayList<>());

                    }
                }
                default -> throw new NVException("Mode không đúng định dạng: " + mode);
            }
        }

        HttpHeaders headers = new HttpHeaders();
        headers.add(HttpHeaders.CONTENT_TYPE, "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        headers.setContentDispositionFormData("inline", encodedFilename);
        return ResponseEntity
                .ok()
                .headers(headers)
                .body(out.toByteArray());
    }

    public boolean isComplete(BookingOrderExportForm request) {
        BookingOrderFilterForm params = request.getFilters();
       for (Field field : BookingOrderFilterForm.class.getDeclaredFields()) {
           field.setAccessible(true);
           try {
               Object value = field.get(params);
               if (value == null) {
                   return false;
               }
           } catch (IllegalAccessException e) {
               log.error("Error accessing field {}: {}", field.getName(), e.getMessage());
               return false;
           }
       }  return true;
    }

    private void setUserNameMapAndNameMerchantMap(List<BookingOrder> orders,
                                                  boolean isAdminMerchant,
                                                  boolean isStaffInternal,
                                                  Map<String, String> merchantNameMap,
                                                  Map<String, String> userNameMap) {
        if (isAdminMerchant || orders.isEmpty()) {
            return;
        }

        if (!isStaffInternal) {
            merchantNameMap.putAll(
                    getMerchantNameMap(orders, TypeInfo.GET_NAME_MERCHANT.getValue())
            );
        }
        userNameMap.putAll(
                getUserNameMap(orders, TypeInfo.GET_USER_NAME.getValue())
        );
    }

    private void writeRow(Worksheet sheet,
                          int row,
                          BookingOrder data,
                          Map<String, String> mapMerchantName,
                          Map<String, String> mapUserName,
                          boolean isAdminMerchant,
                          boolean isStaffInternal) {
        int col = 0;
        MapBookingOrderView mapBookingOrderView = this.handleBookingOrder(data, null,null);
        sheet.value(row, col++, data.getOrderCode());
        sheet.value(row, col++, mapBookingOrderView.getPeopleOrder());
        sheet.value(row, col++, DateUtils.formatToDdMMYYYY(data.getCreatedAt()));
        sheet.value(row, col++, mapBookingOrderView.getProductType());
        if (mapBookingOrderView.getPackageName() != null && !mapBookingOrderView.getPackageName().isEmpty()) {
            StringBuilder sb = new StringBuilder();
            for (String name : mapBookingOrderView.getPackageName()) {
                if (name != null && !name.isBlank()) {
                    if (!sb.isEmpty()) {
                        sb.append(", ");
                    }
                    sb.append(name);
                }
            }
            sheet.value(row, col++, sb.toString());
        }

        if (!isAdminMerchant && !isStaffInternal) {
            sheet.value(row, col++, mapMerchantName.getOrDefault(data.getPartnerCode(), ""));
        }

        Map<String,Object> moreInfo = data.getMoreInfo();
        CreateBookingForm form = objectMapper.convertValue(moreInfo, CreateBookingForm.class);
        Set<String> regionName =  form.getOrders().stream()
                .flatMap(order -> order.getLocations().stream())
                .map(CreateBookingForm.Location::getRegionName)
                .collect(Collectors.toSet());
        log.info("regionName {}",regionName);
        String join = String.join(",",regionName );
        sheet.value(row, col++, data.getChannel());
        sheet.value(row, col++, join);
        sheet.value(row, col++, data.getTotalPrice());
        sheet.value(row, col++, PaymentStatus.fromValue(data.getPaymentStatus()).getVietnamese());
        sheet.value(row, col++, BookingOrderStatus.fromValue(data.getOrderStatus()).getVietnamese());
        if (!isAdminMerchant) {
            sheet.value(row, col, mapUserName.getOrDefault(data.getUuidAccountStaff(), ""));
        }
    }

    private void saveBookingOrderInvoice(BookingOrder bookingOrder, ConfirmBookingOrderForm request) {
        if (StringUtils.hasText(bookingOrder.getInvoiceNumber())) {
            throw new NVException("Đơn hàng đã có số hóa đơn, không thể cập nhật lại", true);
        }
        if (StringUtils.hasText(request.getInvoiceNumber())) {
            if (request.getInvoiceNumber().length() > 8) {
                throw new NVException("Số hóa đầu vào tối đa 8 ký tự.", true);
            }
            String regexInvoiceNumber = "^[a-zA-Z0-9._-]+$";
            if (!request.getInvoiceNumber().matches(regexInvoiceNumber)) {
                throw new NVException("Số hóa đơn chỉ cho phép chữ, số, và ký tự: '.', '_', '-'.", true);
            }
            bookingOrder.setInvoiceNumber(request.getInvoiceNumber());
            Invoice bookingOrderInvoice = invoiceRepository.findByOrderCode(bookingOrder.getOrderCode());
            if (bookingOrderInvoice == null) {
                bookingOrderInvoice = new Invoice();
                bookingOrderInvoice.setOrderCode(bookingOrder.getOrderCode());
                bookingOrderInvoice.setInvoiceStatus(InvoiceStatus.PENDING.getValue());
                bookingOrderInvoice.setInputInvoiceNumber(request.getInvoiceNumber());
                bookingOrderInvoice.setCreatedAt(LocalDateTime.now());
                invoiceRepository.save(bookingOrderInvoice);
            }  else {
                throw new NVException(ErrorCode.INVOICE_NUMBER_ALREADY_EXISTS);
            }
        } else {
            throw new NVException(ErrorCode.NO_INPUT_INVOICE_NUMBER_YET);
        }
    }

    @Override
    @Transactional
    public ResponseObject cancelBookingOrder(BookingOrderCancelForm request) {
        String uuid = SecurityUtils.getUuidKeycloak();
        LocalDateTime now = LocalDateTime.now();


        try {
            BookingOrder bookingOrder = this.findById(request.getId());

            if (!CollectionUtils.isEmpty(bookingOrder.getFiles())) {
                throw new NVException(ErrorCode.THE_ORDER_ALREADY_HAS_A_TICKET_FILE);
            }

            Map<String, Object> moreInfo = bookingOrder.getMoreInfo();
            List<CreateBookingForm.Order> orders = objectMapper.convertValue(moreInfo.get(Constant.KeyAvailable.ORDERS), new TypeReference<>() {});
            for (CreateBookingForm.Order order : orders) {
                if (List.of(Constant.ProductType.SPA, Constant.ProductType.TICKET).contains(order.getProductType().getCode())) {
                    if (bookingOrder.getServiceStatus() != null && !bookingOrder.getServiceStatus().equals(BookingServiceStatus.PENDING.getCode())) {
                        throw new NVException(ErrorCode.CANNOT_CANCEL_ISSUED_TICKET);
                    }
                } else {
                    ValidationUtils.validateExpireCancel(order.getCheckInDate(), order.getCancelUnit(), order.getCancelDuration(), bookingOrder.getPaymentStatus(), bookingOrder.getOrderStatus());
                }
            }
            Map<String, Object> cancelInfo = new HashMap<>();
            cancelInfo.put(Constant.KeyAvailable.REASON, request.getReasonCancel());
            cancelInfo.put(Constant.KeyAvailable.REQUEST_DATE, now);
            cancelInfo.put(Constant.KeyAvailable.TYPE, Constant.KeyAvailable.ADMIN);
            cancelInfo.put(Constant.KeyAvailable.ID_USER_REQUEST, uuid);
            moreInfo.put(Constant.KeyAvailable.CANCEL_INFO, cancelInfo);

            bookingOrder.setMoreInfo(moreInfo);
            bookingOrder.setOrderStatus(BookingOrderStatus.CANCELED.getValue());
            if (PaymentStatus.SUCCESS.getValue().equals(bookingOrder.getPaymentStatus())) {
                bookingOrder.setPaymentStatus(PaymentStatus.AWAIT_REFUNDED.getValue());
                saveBookingOrderCustomer(bookingOrder, now);
            } else {
                bookingOrder.setPaymentStatus(PaymentStatus.NO_REFUND.getValue());
            }
            bookingOrder.setUpdatedAt(now);
            bookingOrder.setOrderStatus(BookingOrderStatus.CANCELED.getValue());
            bookingOrderRepository.save(bookingOrder);
            MailTemplate mailTemplate = mailTemplateRepository.findByCode("ADMIN_CANCEL");
            mailService.sendMailPaymentOrder(mailTemplate, mailTemplateService.buildEmailProduct(bookingOrder,
                    objectMapper.convertValue(bookingOrder.getMoreInfo().get(Constant.KeyAvailable.ORDERS), new TypeReference<>() {}),
                    false));
        } catch (Exception e) {
            throw new NVException(e.getMessage());
        }
        return new ResponseObject(true, null, ErrorCode.SUCCESS.toString(), ErrorCode.SUCCESS.toString(), null, "true");
    }

    @Override
    public void saveBookingOrderCustomer(BookingOrder bookingOrder, LocalDateTime now) {
        RefundRequest refundRequest = new RefundRequest();
        refundRequest.setRequestCode(bookingCommandService.generateRefundRequestCode());
        refundRequest.setOrderCode(bookingOrder.getOrderCode());
        refundRequest.setStatus(RefundRequestStatus.PENDING.getValue());
        refundRequest.setCreatedAt(now);

        Map<String, Object> moreInfo = new HashMap<>();
        List<RefundRequestForm.PackageRefund> packageRefundList = new ArrayList<>();
        List<CreateBookingForm.Order> orders = objectMapper.convertValue(bookingOrder.getMoreInfo().get(Constant.KeyAvailable.ORDERS), new TypeReference<>() {});
        Map<BookingCommandService.Key, List<CreateBookingForm.Order>> orderMap = orders.stream().collect(Collectors.groupingBy(this::buildKey));
        for (Map.Entry<BookingCommandService.Key, List<CreateBookingForm.Order>> entry : orderMap.entrySet()) {
            RefundRequestForm.PackageRefund refundRequestForm = new RefundRequestForm.PackageRefund();
            refundRequestForm.setPackageId(entry.getKey().id());
            refundRequestForm.setPackageName(entry.getKey().field());
            List<CreateBookingForm.Ticket> tickets = entry.getValue().stream()
                    .map(CreateBookingForm.Order::getTickets)
                    .flatMap(List::stream)
                    .toList();
            String productTypeCode = entry.getValue().stream()
                    .map(CreateBookingForm.Order::getProductType)
                    .map(ProductTypeView::getCode)
                    .findFirst()
                    .orElse(null);
            List<RefundRequestForm.TicketRefund> ticketRefundList = tickets.stream().map(e -> {
                RefundRequestForm.TicketRefund ticketRefund = new RefundRequestForm.TicketRefund();
                ticketRefund.setIdClassify(e.getIdClassify());
                ticketRefund.setClassify(e.getClassify());
                ticketRefund.setQuantity(Long.valueOf(e.getQuantity()));
                ticketRefund.setRefundAmount(e.getPrice().doubleValue());
                if (List.of(Constant.ProductType.SPA, Constant.ProductType.TICKET).contains(productTypeCode)) {
                    // xử lý đoạn thêm thông tin của người tham gia đối với loại tour và cruise
                }
                return ticketRefund;
            }).toList();
            refundRequestForm.setTicketRefundList(ticketRefundList);
            packageRefundList.add(refundRequestForm);
        }
        moreInfo.put("packageRefundList", packageRefundList);
        refundRequest.setMoreInfo(moreInfo);
        refundRequest.setRefundAmount(bookingOrder.getPaymentAmount().doubleValue());
        refundRequestRepository.save(refundRequest);
    }

    @Override
    @Transactional
    public ResponseObject requestPaymentBookingOrderForMerchant(List<String> ids) {
        List<BookingOrder> bookingOrders = bookingOrderRepository.findByIdIn(ids);
        if (bookingOrders != null && !bookingOrders.isEmpty()) {

            List<String> orderCodes = bookingOrders.stream().map(BookingOrder::getOrderCode).toList();
            List<BookingOrderMerchant> orderMerchants = bookingOrderMerchantRepository.findBookingOrderMerchantByOrderCodeIn(orderCodes);

            List<String> orderCodeMerchant = orderMerchants.stream().map(BookingOrderMerchant::getCode).toList();
            if (ObjectUtils.isEmpty(orderMerchants) || orderMerchants.size() < ids.size()) {
                List<BookingOrder> orders = bookingOrders.stream()
                        .filter(bookingOrder -> !orderCodeMerchant.contains(bookingOrder.getOrderCode()))
                        .toList();
                BookingOrderMerchant bookingOrderMerchant = new BookingOrderMerchant();
                LocalDateTime now = LocalDateTime.now();
                bookingOrderMerchant.setOrderCode(orderCodes);
                bookingOrderMerchant.setCode(Utils.generateOrderCode("TTNB"));
                bookingOrderMerchant.setStatus(PaymentStatus.PENDING.getValue());
                bookingOrderMerchant.setCreatedAt(now);
                bookingOrderMerchant.setUpdatedAt(now);

                Set<String> partnerCode = new LinkedHashSet<>();
                BigDecimal totalPriceOrder = new BigDecimal(0);
                BigDecimal totalPricePayment = new BigDecimal(0);
                BigDecimal totalPaymentMerchant = new BigDecimal(0);
                for (BookingOrder order : orders) {
                    partnerCode.add(order.getPartnerCode());
                    totalPriceOrder = totalPriceOrder.add(order.getTotalPrice());
                    totalPricePayment = totalPricePayment.add(order.getPaymentAmount());
                    List<CreateBookingForm.Order> orderBook = objectMapper.convertValue(order.getMoreInfo().get(Constant.KeyAvailable.ORDERS), new TypeReference<>() {});
                    totalPaymentMerchant = orderBook.stream().map(o -> {
                        List<CreateBookingForm.Ticket> tickets = o.getTickets();

                        List<ObjectPriceDto> objectPrices =
                                productPackageProgramRepository.findByProductIdAndProductPackageIdContainingAndStatus(
                                        o.getProductId(), o.getPackageId(), LocalDate.parse(o.getCheckInDate()), List.of(2,4,5), null);
                        Map<Long, ObjectPriceDto> objectPriceMap = objectPrices.stream().collect(Collectors.toMap(ObjectPriceDto::getObjectId, op -> op));
                        if (objectPrices.isEmpty()) {
                            throw new NVException(ErrorCode.SYSTEM_BUSY.toString());
                        }

                        Map<Long, List<CreateBookingForm.Ticket>> grouped = tickets.stream().collect(Collectors.groupingBy(CreateBookingForm.Ticket::getIdClassify));
                        return grouped.entrySet().stream().map(entry -> {
                            Long objectId = entry.getKey();
                            List<CreateBookingForm.Ticket> ticketList = entry.getValue();

                            ObjectPriceDto objectPrice = objectPriceMap.get(objectId);

                            int totalQuantity = ticketList.stream()
                                    .mapToInt(CreateBookingForm.Ticket::getQuantity)
                                    .sum();
                            BigDecimal totalPrice = ticketList.stream().map(CreateBookingForm.Ticket::getPrice).reduce(BigDecimal.ZERO, BigDecimal::add);
                            return totalPrice.subtract(objectPrice.getPlatformFee()
                                    .multiply(BigDecimal.valueOf(totalQuantity)));
                        }).reduce(BigDecimal.ZERO, BigDecimal::add);
                    })
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

                }
                if (partnerCode.isEmpty()) {
                    log.error("partnerCode is empty");
                    throw new NVException(ErrorCode.SYSTEM_BUSY);
                }
                bookingOrderMerchant.setPartnerCode(partnerCode.iterator().next());
                bookingOrderMerchant.setTotalPrice(totalPriceOrder);
                bookingOrderMerchant.setTotalPriceUser(totalPricePayment);
                bookingOrderMerchant.setTotalPriceMerchant(totalPaymentMerchant);
                bookingOrderMerchantRepository.save(bookingOrderMerchant);
                return new ResponseObject(true, null , ErrorCode.SUCCESS.toString(), ErrorCode.SUCCESS.toString(), String.valueOf(LocalDateTime.now().getSecond()), "true");
            } else {
                List<String> orderRequested = orderCodes.stream().filter(orderCode -> !orderCodeMerchant.contains(orderCode)).toList();
                String message = messageTemplateRepository.findByCodeAndLanguage(ErrorCode.ONLY_MERCHANT_REQUESTED.toString(), "vi")
                        .map(MessageTemplate::getMessage)
                        .orElse(ErrorCode.SYSTEM_BUSY.toString());
                message = message.formatted(String.join(", ", orderRequested)).toLowerCase(Locale.ROOT);
                throw new NVException(message, true);
            }
        }
        return new ResponseObject(true, null , ErrorCode.ERRORS.toString(), ErrorCode.ERRORS.toString(), String.valueOf(LocalDateTime.now().getSecond()), "fail");
    }

    private boolean checkMemberRefund(List<RefundRequestForm.PackageRefund> packageRefundList, Long packageId, String dateOfBirth) {
        if (CollectionUtils.isEmpty(packageRefundList)) {
            return false;
        }
        return packageRefundList.stream()
                .filter(pkg -> Objects.equals(pkg.getPackageId(), packageId))
                .filter(pkg -> !CollectionUtils.isEmpty(pkg.getTicketRefundList()))
                .flatMap(pkg -> pkg.getTicketRefundList().stream())
                .filter(ticket -> !CollectionUtils.isEmpty(ticket.getDateOfBirthMemberRefundList()))
                .flatMap(ticket -> ticket.getDateOfBirthMemberRefundList().stream()).anyMatch(dateOfBirth::equals);
    }

    private BookingCommandService.Key buildKey(CreateBookingForm.Order order) {
        return new BookingCommandService.Key(order.getPackageId(), order.getPackageName());
    }
}
