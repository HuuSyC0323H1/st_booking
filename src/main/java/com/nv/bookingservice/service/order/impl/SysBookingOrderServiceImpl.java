package com.nv.bookingservice.service.order.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nv.bookingservice.api.forms.order.*;
import com.nv.bookingservice.api.forms.ticket.BookingTicketMailInfo;
import com.nv.bookingservice.api.forms.ticket.CreateBookingForm;
import com.nv.bookingservice.api.view.ResponseObject;
import com.nv.bookingservice.api.view.order.*;
import com.nv.bookingservice.api.view.order.native_query.BookingOrderCountNativeQuery;
import com.nv.bookingservice.api.view.user.MerchantRes;
import com.nv.bookingservice.api.view.user.UsersInfoView;
import com.nv.bookingservice.infrastructure.config.ApplicationConfig;
import com.nv.bookingservice.infrastructure.constants.*;
import com.nv.bookingservice.infrastructure.exception.NVException;
import com.nv.bookingservice.infrastructure.exception.ResourceNotFound;
import com.nv.bookingservice.infrastructure.proxy.UserProxy;
import com.nv.bookingservice.infrastructure.rabbitmq.producer.SendFileTransferProducer;
import com.nv.bookingservice.model.MailTemplate;
import com.nv.bookingservice.model.Province;
import com.nv.bookingservice.model.document.*;
import com.nv.bookingservice.model.product.Product;
import com.nv.bookingservice.model.product.ProductLocation;
import com.nv.bookingservice.repositories.MailTemplateRepository;
import com.nv.bookingservice.repositories.ProvinceRepository;
import com.nv.bookingservice.repositories.nosql.*;
import com.nv.bookingservice.repositories.product.ContentRepository;
import com.nv.bookingservice.repositories.product.ProductRepository;
import com.nv.bookingservice.service.MailService;
import com.nv.bookingservice.service.TicketBookingService;
import com.nv.bookingservice.service.order.SysBookingOrderService;
import com.nv.bookingservice.utils.DateUtils;
import com.nv.bookingservice.utils.SecurityUtils;
import com.nv.bookingservice.utils.Utils;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.ObjectUtils;
import org.dhatim.fastexcel.Workbook;
import org.dhatim.fastexcel.Worksheet;
import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.*;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.io.IOException;
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.net.URI;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
public class SysBookingOrderServiceImpl implements SysBookingOrderService {

    private static final Logger log = LoggerFactory.getLogger(SysBookingOrderServiceImpl.class);

    private final BookingOrderRepository bookingOrderRepository;

    private final UserProxy userProxy;

    private final MongoTemplate mongoTemplate;

    private final ModelMapper modelMapper;

    private final ApplicationConfig applicationConfig;

    private final SendFileTransferProducer sendFileTransferProducer;

    private final BookingOrderMerchantRepository bookingOrderMerchantRepository;

    private final BookingOrderCustomerRepository bookingOrderCustomerRepository;

    private final MailService mailService;
    private final TicketBookingService ticketBookingService;

    private final InvoiceRepository invoiceRepository;
    private final ProductRepository productRepository;
    private final ContentRepository contentRepository;
    private final RegionRepository regionRepository;
    private final ProvinceRepository provinceRepository;
    private final MailTemplateRepository mailTemplateRepository;

    private final RedisTemplate<String, Object> redisTemplate;
    private final ObjectMapper objectMapper;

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
                                                         Pageable pageable) {
        log.info("searchBookingOrder: Call API searchBookingOrder Success!");
        Integer typeRole = SecurityUtils.getTypeRole();
        Query query = this.buildSearchQuery(typeRole, code, regionId, startDate, endDate, orderStatus, nameProduct,
                productPackageId, peopleOrder, phone, email, productType, channel, paymentStatus, minPrice, maxPrice, nameMerchant, nameStaff, isRequestPayment);
        query.with(
                PageRequest.of(
                        pageable.getPageNumber(),
                        pageable.getPageSize(),
                        Sort.by(Sort.Direction.DESC, "created_at")
                )
        );
        List<BookingOrder> data = mongoTemplate.find(query, BookingOrder.class);
        long total = mongoTemplate.count(Query.of(query).limit(-1).skip(-1), BookingOrder.class);
        boolean isAdminMerchant = Constant.Account.ADMIN_MERCHANT.equals(typeRole);
        boolean isStaffInternal = Constant.Account.STAFF_INTERNAL.equals(typeRole);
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
                    bookingOrderPageView.setOrderStatus(order.getOrderStatus());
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
                        bookingOrderPageView.setProvinceName(mapBookingOrderView.getProvinceName().getFirst());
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
        List<Region> regions = regionRepository.findAllById(regionIds);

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
                .collect(Collectors.toMap(
                        Product::getId,
                        product -> resolveProvince(product, contentMap, regionMap, provinceMap)
                ));
    }

    private Province resolveProvince(Product product, Map<String, Content> contentMap, Map<String, Region> regionMap, Map<Long, Province> provinceMap) {
        if (product.getLocations() == null) return null;

        for (ProductLocation loc : product.getLocations()) {
            Content content = contentMap.get(loc.getIdLocation());
            if (content == null || content.getRegion() == null || Boolean.TRUE.equals(loc.getIsPlace())) continue;

            for (String regionId : content.getRegion()) {
                Region region = regionMap.get(regionId);
                if (region == null) continue;

                Long provinceId = region.getMappingLocation();
                if (provinceId != null) {
                    return provinceMap.get(provinceId);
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



    private void buildElemCriteria(String nameProduct,
                                   Integer productPackageId,
                                   String regionId,
                                   List<Integer> productType,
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

        if (productType != null && !CollectionUtils.isEmpty(productType)) {
            orderElemCriteria.add(
                    Criteria.where("productType._id").in(productType)
            );
        }

        // ===== locations.provinceId =====
        if (StringUtils.hasText(regionId)) {
            orderElemCriteria.add(Criteria.where("locations.regionId").is(regionId)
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
                                   List<String> code,
                                   List<String> orderStatus,
                                   String peopleOrder,
                                   String phone,
                                   String email,
                                   String channel,
                                   List<Integer> paymentStatus,
                                   Double minPrice,
                                   Double maxPrice,
                                   String startDate,
                                   String endDate,
                                   String nameMerchant,
                                   String nameStaff) {

        if (code != null && !CollectionUtils.isEmpty(code)) {
            if (code.size() == 1) {
                rootCriteria.add(
                        Criteria.where("order_code").regex(code.getFirst(), "i")
                );
            } else {
                rootCriteria.add(
                        Criteria.where("order_code").in(code)
                );
            }
        }

        if (StringUtils.hasText(nameMerchant)) {
            rootCriteria.add(
                    Criteria.where("partner_code").is(nameMerchant)
            );
        }
        if (StringUtils.hasText(nameStaff)) {
            rootCriteria.add(
                    Criteria.where("uuid_account_staff").is(nameStaff)
            );
        }

        if (orderStatus != null && !CollectionUtils.isEmpty(orderStatus)) {
            rootCriteria.add(
                    Criteria.where("order_status").in(orderStatus)
            );
        }

        if (StringUtils.hasText(peopleOrder)) {
            String[] words = peopleOrder.trim().split("\\s+");

            for (String word : words) {
                rootCriteria.add(new Criteria().orOperator(
                        Criteria.where("more_info.customer.firstName").regex(word, "i"),
                        Criteria.where("more_info.customer.lastName").regex(word, "i")
                ));
            }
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

        if (paymentStatus != null && !CollectionUtils.isEmpty(paymentStatus)) {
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

        if (StringUtils.hasText(startDate) && StringUtils.hasText(endDate)) {
            LocalDateTime dayStart = DateUtils.formatToStartOfDay(startDate);
            LocalDateTime dayEnd = DateUtils.formatToEndOfDay(endDate);
            rootCriteria.add(
                    Criteria.where("created_at")
                            .gte(dayStart)
                            .lte(dayEnd)
            );
        } else if (StringUtils.hasText(startDate)) {
            // Chỉ có startDate
            LocalDateTime dayStart = DateUtils.formatToStartOfDay(startDate);
            rootCriteria.add(Criteria.where("created_at")
                    .gte(dayStart));
        } else if (StringUtils.hasText(endDate)) {
            // Chỉ có endDate
            LocalDateTime dayEnd = DateUtils.formatToEndOfDay(endDate);
            rootCriteria.add(Criteria.where("created_at")
                    .lte(dayEnd));
        }
    }

    @Override
    public BookingOrderView detailBookingOrder(String orderId) throws ResourceNotFound {
        log.info("detailBookingOrder: Call API detailBookingOrder Success {}!", orderId);
        BookingOrder bookingOrder = this.findById(orderId);
        BookingOrderView bookingOrderView = new BookingOrderView();
        modelMapper.map(bookingOrder, bookingOrderView);
        bookingOrderView.setDiscountAmount(bookingOrder.getTotalPrice().compareTo(bookingOrder.getPaymentAmount()) < 0 ? bookingOrder.getTotalPrice() : bookingOrder.getTotalPrice().subtract(bookingOrder.getPaymentAmount()));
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
        return bookingOrderView;
    }

    @Override
    @Transactional
    public ResponseObject confirmBookingOrder(ConfirmBookingOrderForm request) throws ResourceNotFound {
        log.info("confirmBookingOrder: Call API confirmBookingOrder Success!");
        BookingOrder bookingOrder = this.findById(request.getId());
        List<CreateBookingForm.Order> orders = this.getOrders(bookingOrder);
        if (orders != null && !orders.isEmpty()) {
            boolean checkTimeHours = this.ifAfter5PM();
            List<String> productType = orders.stream().filter(o -> o.getProductType().getCode().equals(Constant.ProductType.TICKET) || o.getProductType().getCode().equals(Constant.ProductType.SPA))
                    .map(o -> o.getProductType().getCode()).toList();
            if (request.getFiles() != null && !request.getFiles().isEmpty()) {
                List<FileBookingOrder> pathFileTicket = this.transferPathFile(request.getFiles());
                log.info("pathFileTicket {}", pathFileTicket);
                bookingOrder.setFiles(pathFileTicket);
                if (ObjectUtils.isNotEmpty(productType)) {
                    this.saveBookingOrderMerchant(bookingOrder);
                }
                // trước 5h chiều thì gửi vé cho user. sau 5h chiều thì để 0h 1 phút ngày hôm sau gửi vé cho user
                if (!checkTimeHours) {
                    MailTemplate mailTemplate = mailTemplateRepository.findByCode("EXPORT_INFO");
                    BookingTicketMailInfo bookingTicketMailInfo = ticketBookingService.buildEmailProduct(bookingOrder,
                            objectMapper.convertValue(bookingOrder.getMoreInfo().get(Constant.KeyAvailable.ORDERS), new TypeReference<>() {}),
                            false);
                    bookingTicketMailInfo.setStatus(BookingOrderStatus.EXPORT_TICKET.getVietnamese());
                    mailService.sendMailPaymentOrder(mailTemplate, bookingTicketMailInfo);
                }
                bookingOrder.setOrderStatus(BookingOrderStatus.WAIT_EXPORT_INVOICED.getValue());
            } else {
                bookingOrder.setOrderStatus(BookingOrderStatus.CONFIRM.getValue());
            }

            if (StringUtils.hasText(request.getUuidAccountStaff())) {
                bookingOrder.setUuidAccountStaff(request.getUuidAccountStaff());
            }
            bookingOrder.setUpdatedAt(LocalDateTime.now());
            if (bookingOrder.getInvoiceNumber() == null && StringUtils.hasText(request.getInvoiceNumber())) {
                bookingOrder.setInvoiceNumber(request.getInvoiceNumber());
                this.saveBookingOrderInvoice(bookingOrder);
            }
            redisTemplate.delete("ORDER_PENDING_CONFIRM:" + bookingOrder.getOrderCode());
            bookingOrderRepository.save(bookingOrder);
        }
        return new ResponseObject(ErrorCode.SUCCESS.toString(), ErrorCode.SUCCESS.toString(), true);
    }

//    @EventListener(ApplicationReadyEvent.class)
//    public void init() {
//        try {
//            BookingOrder bookingOrder = this.findById("69ef1e996d78ade1cad6d762");
//            MailTemplate mailTemplate = mailTemplateRepository.findByCode("EXPORT_INFO");
//            BookingTicketMailInfo bookingTicketMailInfo = ticketBookingService.buildEmailProduct(bookingOrder,
//                    objectMapper.convertValue(bookingOrder.getMoreInfo().get(Constant.KeyAvailable.ORDERS), new TypeReference<>() {}),
//                    false);
//            bookingTicketMailInfo.setStatus(BookingOrderStatus.EXPORT_TICKET.getVietnamese());
//            bookingTicketMailInfo.setStatusCode(BookingOrderStatus.EXPORT_TICKET.getValue());
//            mailService.sendMailPaymentOrder(mailTemplate, bookingTicketMailInfo);
//        } catch (Exception e) {
//            log.error(e.getMessage(), e);
//        }
//    }

    private List<CreateBookingForm.Order> getOrders(BookingOrder bookingOrder) {
        Map<String, Object> moreInfo = bookingOrder.getMoreInfo();
        Object ordersObj = moreInfo.get(Constant.KeyAvailable.ORDERS);
        List<CreateBookingForm.Order> orders = Collections.emptyList();
        if (ordersObj instanceof List<?> ordersRaw && !ordersRaw.isEmpty() && ordersRaw.getFirst() instanceof CreateBookingForm.Order) {
            orders = (List<CreateBookingForm.Order>) ordersRaw;

        }
        return orders;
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
            entityFileBookingOrder.setUuidAccount(file.getUuidAccount());
            entityFileBookingOrder.setName(file.getName());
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
                    fileBookingOrderView.setUuidAccount(files.getUuidAccount());
                    fileBookingOrderView.setCreatedAt(files.getCreatedAt());
                    fileBookingOrderView.setNameUpload(nameMap.getOrDefault(files.getUuidAccount(), ""));
                    return fileBookingOrderView;
                })
                .toList();
    }

    private void saveBookingOrderMerchant(BookingOrder bookingOrder) {
        boolean existedBookingOrderMerchant = bookingOrderMerchantRepository.existsByOrderCode(bookingOrder.getOrderCode());
        if (!existedBookingOrderMerchant) {
            LocalDateTime now = LocalDateTime.now();
            BookingOrderMerchant bookingOrderMerchant = new BookingOrderMerchant();
            bookingOrderMerchant.setCode(Utils.generateTTNBCode());
            bookingOrderMerchant.setOrderCode(List.of(bookingOrder.getOrderCode()));
            bookingOrderMerchant.setPartnerCode(bookingOrder.getPartnerCode());
            bookingOrderMerchant.setTotalPrice(bookingOrder.getTotalPrice());
            bookingOrderMerchant.setStatus(BookingOrderMerchantStatus.WAIT_PAYMENT.getValue());
            bookingOrderMerchant.setCreatedAt(now);
            bookingOrderMerchant.setUpdatedAt(now);
            bookingOrderMerchantRepository.save(bookingOrderMerchant);
        }
    }

    private Query buildSearchQuery(Integer typeRole,
                                   List<String> code,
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
                                   Boolean isRequestPayment) {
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
        if (Boolean.TRUE.equals(isRequestPayment)) {
            rootCriteria.add(Criteria.where("more_info.orders.productType.code").ne(Constant.ProductType.TICKET));
        }
        this.buildRootCriteria(rootCriteria, code, orderStatus, peopleOrder, phone, email, channel, paymentStatus, minPrice, maxPrice, startDate, endDate, nameMerchant, nameStaff);
        this.buildElemCriteria(nameProduct, productPackageId, regionId, productType, rootCriteria);
        if (!rootCriteria.isEmpty()) {
            query.addCriteria(
                    new Criteria().andOperator(
                            rootCriteria.toArray(new Criteria[0])
                    )
            );
        }
        return query;
    }



    private void fetchAllOrdersAndWrite(Worksheet sheet,
                                        int rowIndex,
                                        boolean isAdminMerchant,
                                        boolean isStaffInternal,
                                        Map<String, String> mapMerchantName,
                                        Map<String, String> mapUserName,
                                        Query baseQuery) {
        int page = 0;
        while (true) {
            baseQuery.with(PageRequest.of(page, 400));

            List<BookingOrder> batch = mongoTemplate.find(baseQuery, BookingOrder.class);
            if (batch.isEmpty()) break;

            this.setUserNameMapAndNameMerchantMap(batch, isAdminMerchant, isStaffInternal, mapMerchantName, mapUserName);
            for (BookingOrder item : batch) {
                writeRow(sheet, rowIndex++, item, mapMerchantName, mapUserName, isAdminMerchant, isStaffInternal);
            }
            page++;
        }
    }


    @Override
    public void exportExcel(BookingOrderExportForm request,
                            HttpServletResponse response) throws IOException {
        Integer typeRole = SecurityUtils.getTypeRole();
        BookingOrderModeExcel mode = this.parseMode(request.getMode());
        Map<String, String> mapMerchantName = new HashMap<>();
        Map<String, String> mapUserName = new HashMap<>();
        boolean isAdminMerchant = Constant.Account.ADMIN_MERCHANT.equals(typeRole);
        boolean isStaffInternal = Constant.Account.STAFF_INTERNAL.equals(typeRole);

        try (Workbook workbook = new Workbook(response.getOutputStream(), "Booking Orders", "1.0")) {
            Worksheet sheet = workbook.newWorksheet("Danh Sách Đơn Hàng");
            writeHeader(sheet, isAdminMerchant, isStaffInternal);
            int rowIndex = 1;

            switch (mode) {
                case SELECTED -> {
                    List<String> selectedIds = request.getSelectedId();
                    if (selectedIds == null || selectedIds.isEmpty()) {
                        fetchAllOrdersAndWrite(sheet, rowIndex, isAdminMerchant, isStaffInternal, mapMerchantName, mapUserName, new Query());
                        return;
                    }
                    Query query = new Query(Criteria.where("_id").in(selectedIds));
                    List<BookingOrder> orders =
                            mongoTemplate.find(query, BookingOrder.class);
                    this.setUserNameMapAndNameMerchantMap(orders, isAdminMerchant, isStaffInternal, mapMerchantName, mapUserName);
                    for (BookingOrder item : orders) {
                        writeRow(sheet, rowIndex++, item, mapMerchantName, mapUserName, isAdminMerchant, isStaffInternal);
                    }
                }

                case FILTER -> {
                    BookingOrderFilterForm params = request.getFilters();
                    if (params != null  && this.isComplete(request)) {
                        log.info("vào ko null");
                        Query query = this.buildSearchQuery(
                                typeRole,
                                params.getCode(),
                                params.getRegionId(),
                                params.getStartDate(),
                                params.getEndDate(),
                                params.getOrderStatus(),
                                params.getNameProduct(),
                                params.getProductPackageId(),
                                params.getPeopleOrder(),
                                params.getPhone(),
                                params.getEmail(),
                                params.getProductType(),
                                params.getChannel(),
                                params.getPaymentStatus(),
                                params.getMinPrice(),
                                params.getMaxPrice(),
                                params.getNameMerchant(),
                                params.getNameStaff(),
                                params.getIsRequestPayment()
                        );
                        fetchAllOrdersAndWrite(sheet, rowIndex, isAdminMerchant, isStaffInternal, mapMerchantName, mapUserName, query);
                    } else {
                        fetchAllOrdersAndWrite(sheet, rowIndex, isAdminMerchant, isStaffInternal, mapMerchantName, mapUserName, new Query());

                    }

                }
                default -> throw new NVException("Mode không đúng định dạng: " + mode);
            }
        }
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





    private void writeHeader(Worksheet sheet, boolean isAdminMerchant, boolean isStaffInternal) {
        int col = 0;
        writeHeaderCell(sheet, col++, "Mã DH");
        writeHeaderCell(sheet, col++, "Người đặt hàng");
        writeHeaderCell(sheet, col++, "Thời gian đặt hàng");
        writeHeaderCell(sheet, col++, "Loại dịch vụ");
        writeHeaderCell(sheet, col++, "Dịch vụ sử dụng");

        if (!isAdminMerchant && !isStaffInternal) {
            writeHeaderCell(sheet, col++, "Nhà cung cấp");
        }
        writeHeaderCell(sheet, col++, "Nguồn");
        writeHeaderCell(sheet, col++, "Tỉnh/TP");
        writeHeaderCell(sheet, col++, "Tổng tiền");
        writeHeaderCell(sheet, col++, "Trạng thái thanh toán");
        writeHeaderCell(sheet, col++, "Trạng thái đơn hàng");
        if (!isAdminMerchant) {
            writeHeaderCell(sheet, col++, "Mã nhân viên");
        }
    }

    private void writeHeaderCell(Worksheet sheet, int col, String title) {
        sheet.style(0, col)
                .bold()
                .horizontalAlignment("center")
                .verticalAlignment("center")
                .set();
        sheet.value(0, col, title);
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
            sheet.value(row, col++, mapUserName.getOrDefault(data.getUuidAccountStaff(), ""));
        }
    }

    private BookingOrderModeExcel parseMode(String mode) {
        try {
            return BookingOrderModeExcel.valueOf(mode);
        } catch (Exception e) {
            throw new NVException("Mode không đúng định dạng " + mode);
        }
    }

    private void saveBookingOrderInvoice(BookingOrder bookingOrder) {
        Invoice bookingOrderInvoice = invoiceRepository.findByOrderCode(bookingOrder.getOrderCode());
        if (bookingOrderInvoice == null) {
            bookingOrderInvoice = new Invoice();
            bookingOrderInvoice.setOrderCode(bookingOrder.getOrderCode());
            bookingOrderInvoice.setInvoiceStatus(0);
            bookingOrderInvoice.setCreatedAt(LocalDateTime.now());
        } else {
            bookingOrderInvoice.setInvoiceStatus(StringUtils.hasText(bookingOrder.getInvoiceNumber()) ? 1 : 0);
            bookingOrderInvoice.setUpdatedAt(LocalDateTime.now());
        }
        invoiceRepository.save(bookingOrderInvoice);
    }

    @Override
    @Transactional
    public ResponseObject cancelBookingOrder(BookingOrderCancelForm request) {
        String uuid = SecurityUtils.getUuidKeycloak();
        LocalDateTime now = LocalDateTime.now();


        try {
            BookingOrder bookingOrder = this.findById(request.getId());

            List<FileBookingOrder> files = Optional.ofNullable(bookingOrder.getFiles()).orElse(Collections.emptyList());
            Boolean isValid = !files.isEmpty() && files
                    .stream().allMatch(file ->
                          file !=null && file.getUrl() != null && !file.getUrl().isBlank() &&
                                    file.getName() != null && !file.getName().isBlank() &&
                                    file.getUuidAccount() != null && !file.getUuidAccount().isBlank() &&
                                    file.getCreatedAt() != null
                    );
            log.info("isvalid {}",isValid);
            if (isValid) {
                throw new NVException(ErrorCode.THE_ORDER_ALREADY_HAS_A_TICKET_FILE);
            }

            Map<String, Object> moreInfo = bookingOrder.getMoreInfo();
            Map<String, Object> cancelInfo = new HashMap<>();
            cancelInfo.put("reason", request.getReasonCancel());
            cancelInfo.put("requestDate", now);
            cancelInfo.put("type", "Sentrip");
            cancelInfo.put("idUserRequest", uuid);
            moreInfo.put("cancel_info", cancelInfo);

            bookingOrder.setMoreInfo(moreInfo);
            bookingOrder.setOrderStatus(BookingOrderStatus.CANCELED.getValue());
            if (PaymentStatus.SUCCESS.getValue().equals(bookingOrder.getPaymentStatus())) {
                bookingOrder.setPaymentStatus(PaymentStatus.NO_REFUND.getValue());
            } else {
                bookingOrder.setPaymentStatus(PaymentStatus.AWAIT_REFUNDED.getValue());
            }
            bookingOrder.setUpdatedAt(now);
            bookingOrderRepository.save(bookingOrder);
            saveBookingOrderCustomer(bookingOrder, now);
            MailTemplate mailTemplate = mailTemplateRepository.findByCode("ADMIN_CANCEL");
            mailService.sendMailPaymentOrder(mailTemplate, ticketBookingService.buildEmailProduct(bookingOrder,
                    objectMapper.convertValue(bookingOrder.getMoreInfo().get(Constant.KeyAvailable.ORDERS), new TypeReference<>() {}),
                    false));
        } catch (Exception e) {
            log.error(e.getMessage(), e);
        }
        return new ResponseObject(ErrorCode.SUCCESS.toString(), ErrorCode.SUCCESS.toString(), true);
    }

    @Override
    public void saveBookingOrderCustomer(BookingOrder bookingOrder, LocalDateTime now) {
        BookingOrderCustomer bookingOrderCustomer = new BookingOrderCustomer();
        bookingOrderCustomer.setCode(Utils.generateTTKHCode(bookingOrder.getOrderCode()));
        bookingOrderCustomer.setOrderCode(bookingOrder.getOrderCode());
        bookingOrderCustomer.setTotalPrice(bookingOrder.getTotalPrice());
        bookingOrderCustomer.setPaymentAmount(bookingOrder.getPaymentAmount());
        bookingOrderCustomer.setStatus(BookingOrderCustomerStatus.UPDATED.getValue());
        bookingOrderCustomer.setCreatedAt(now);
        bookingOrderCustomer.setUpdatedAt(now);
        bookingOrderCustomerRepository.save(bookingOrderCustomer);
    }

    @Override
    @Transactional
    public ResponseObject requestPaymentBookingOrderForMerchant(List<String> ids) {
        List<BookingOrder> bookingOrders = bookingOrderRepository.findByIdIn(ids);
        if (bookingOrders != null && !bookingOrders.isEmpty()) {
            bookingOrderRepository.saveAll(bookingOrders);
            List<BookingOrderMerchant> bookingOrderMerchantTour = bookingOrders.stream()
                    .map(bookingOrder -> {
                        BookingOrderMerchant bookingOrderMerchant = new BookingOrderMerchant();
                        LocalDateTime now = LocalDateTime.now();
                        bookingOrderMerchant.setOrderCode(List.of(bookingOrder.getOrderCode()));
                        bookingOrderMerchant.setCode(Utils.generateTTNBCode());
                        bookingOrderMerchant.setPartnerCode(bookingOrder.getPartnerCode());
                        bookingOrderMerchant.setTotalPrice(bookingOrder.getTotalPrice());
                        bookingOrderMerchant.setStatus(BookingOrderMerchantStatus.WAIT_PAYMENT.getValue());
                        bookingOrderMerchant.setCreatedAt(now);
                        bookingOrderMerchant.setUpdatedAt(now);
                        return bookingOrderMerchant;
                    })
                    .toList();
            bookingOrderMerchantRepository.saveAll(bookingOrderMerchantTour);
        }
        return new ResponseObject(ErrorCode.SUCCESS.toString(), ErrorCode.SUCCESS.toString(), true);
    }

    @Override
    public BookingOrderCountView countBookingOrdersByOrderStatus() {
        BookingOrderCountNativeQuery bookingOrderCountNativeQuery = bookingOrderRepository.countBookingOrders();
        BookingOrderCountView bookingOrderCountView = new BookingOrderCountView();
        bookingOrderCountView.setTotal(bookingOrderCountNativeQuery.getTotal());
        bookingOrderCountView.setAwaitConfirm(bookingOrderCountNativeQuery.getAwaitConfirm());
        bookingOrderCountView.setConfirm(bookingOrderCountNativeQuery.getConfirm());
        return bookingOrderCountView;
    }

}
