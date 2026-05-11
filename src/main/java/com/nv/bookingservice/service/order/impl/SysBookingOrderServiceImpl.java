package com.nv.bookingservice.service.order.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nv.bookingservice.api.forms.dto.ObjectPriceDto;
import com.nv.bookingservice.api.forms.order.*;
import com.nv.bookingservice.api.forms.ticket.BookingTicketMailInfo;
import com.nv.bookingservice.api.forms.ticket.CreateBookingForm;
import com.nv.bookingservice.api.view.DtoObject;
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
import com.nv.bookingservice.service.MailService;
import com.nv.bookingservice.service.TicketBookingService;
import com.nv.bookingservice.service.order.SysBookingOrderService;
import com.nv.bookingservice.utils.DateUtils;
import com.nv.bookingservice.utils.SecurityUtils;
import com.nv.bookingservice.utils.Utils;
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
    private final TicketBookingService ticketBookingService;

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
    private final BookingOrderCustomerRepository bookingOrderCustomerRepository;
    private final BookingOrderRepository bookingOrderRepository;
    private final ProductPackageProgramRepository productPackageProgramRepository;
    private final PaymentLogRepository paymentLogRepository;
    private final PaymentTransactionRepository paymentTransactionRepository;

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
        BookingOrderFilterForm form = BookingOrderFilterForm.builder().code(code).regionId(regionId).startDate(startDate).endDate(endDate).orderStatus(orderStatus)
                .nameProduct(nameProduct).productPackageId(productPackageId).peopleOrder(peopleOrder).phone(phone).email(email).productType(productType).channel(channel)
                .paymentStatus(paymentStatus).minPrice(minPrice).maxPrice(maxPrice).nameMerchant(nameMerchant).nameStaff(nameStaff).isRequestPayment(isRequestPayment)
                .checkInDate(checkInDate)
                .build();
        DtoObject<BookingOrder> dtoObject = bookingRepositoryCustom.getListBookingOrdersV2(typeRole, form, pageable);
        List<BookingOrder> data = dtoObject.getData();
        long total = dtoObject.getCount();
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
                    List<CreateBookingForm.Order> orders = objectMapper.convertValue(order.getMoreInfo().get(Constant.KeyAvailable.ORDERS), new TypeReference<>() {});
                    bookingOrderPageView.setCheckInDate(orders.getFirst().getHour() + " " + orders.getFirst().getCheckInDate());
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

    @Override
    public BookingOrderView detailBookingOrder(String orderId) throws ResourceNotFound {
        log.info("detailBookingOrder: Call API detailBookingOrder Success {}!", orderId);
        BookingOrder bookingOrder = this.findById(orderId);
        BookingOrderView bookingOrderView = new BookingOrderView();
        modelMapper.map(bookingOrder, bookingOrderView);
        bookingOrderView.setDiscountAmount(bookingOrder.getTotalPrice().compareTo(bookingOrder.getPaymentAmount()) < 0 ? BigDecimal.ZERO : bookingOrder.getTotalPrice().subtract(bookingOrder.getPaymentAmount()));
        List<CreateBookingForm.Order> orders = objectMapper.convertValue(bookingOrder.getMoreInfo().get(Constant.KeyAvailable.ORDERS), new TypeReference<>() {});
        if (bookingOrder.getServiceStatus() != null) {
            BookingServiceStatus serviceStatus = BookingServiceStatus.fromValue(bookingOrder.getServiceStatus());
            bookingOrderView.setServiceStatus(serviceStatus.getDisplayName(orders.getFirst().getProductType().getCode()));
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
        return bookingOrderView;
    }

    @Override
    @Transactional
    public ResponseObject confirmBookingOrder(ConfirmBookingOrderForm request) throws ResourceNotFound {
        log.info("confirmBookingOrder: Call API confirmBookingOrder Success!");
        BookingOrder bookingOrder = this.findById(request.getId());
        if (bookingOrder.getPaymentStatus() == null || bookingOrder.getPaymentStatus() == 0) {
            throw new ResourceNotFound("User chưa thanh toán không thể xác nhận");
        }
        List<CreateBookingForm.Order> orders = objectMapper.convertValue(bookingOrder.getMoreInfo().get(Constant.KeyAvailable.ORDERS), new TypeReference<>() {});
        if (ObjectUtils.isEmpty(orders)) {
            return new ResponseObject(ErrorCode.SUCCESS.toString(), ErrorCode.SUCCESS.toString(), true);
        }

        boolean ticketValid = bookingOrder.getFiles() != null
                && bookingOrder.getFiles().stream().anyMatch(file ->
                file.getUrl() != null
                        && file.getName() != null
                        && file.getUuidAccount() != null
                        && file.getCreatedAt() != null
        );

        if (ticketValid){
            return new ResponseObject(ErrorCode.SUCCESS.toString(), ErrorCode.SUCCESS.toString(), true);
        }



        boolean checkTimeHours = this.ifAfter5PM();
        List<String> productType = orders.stream().filter(o -> o.getProductType().getCode().equals(Constant.ProductType.TICKET) || o.getProductType().getCode().equals(Constant.ProductType.SPA))
                .map(o -> o.getProductType().getCode()).toList();
        if (request.getFiles() != null && !request.getFiles().isEmpty()) {
            List<FileBookingOrder> pathFileTicket = this.transferPathFile(request.getFiles());
            log.info("pathFileTicket {}", pathFileTicket);
            bookingOrder.setFiles(pathFileTicket);

            // trước 5h chiều thì gửi vé cho user. sau 5h chiều thì để 0h 1 phút ngày hôm sau gửi vé cho user
            if (!checkTimeHours && ObjectUtils.isNotEmpty(productType)) {
                this.saveBookingOrderMerchant(bookingOrder);

                bookingOrder.setServiceStatus(BookingServiceStatus.IN_PROGRESS.getCode());
                bookingOrder.setOrderStatus(BookingOrderStatus.WAIT_EXPORT_INVOICED.getValue());
                MailTemplate mailTemplate = mailTemplateRepository.findByCode("EXPORT_INFO");
                BookingTicketMailInfo bookingTicketMailInfo = ticketBookingService.buildEmailProduct(bookingOrder,
                        objectMapper.convertValue(bookingOrder.getMoreInfo().get(Constant.KeyAvailable.ORDERS), new TypeReference<>() {}),
                        false);
                bookingTicketMailInfo.setPaymentStatus(Integer.valueOf(BookingOrderStatus.EXPORT_TICKET.getValue()));
                mailService.sendMailPaymentOrder(mailTemplate, bookingTicketMailInfo);
            } else if (ObjectUtils.isEmpty(productType)) {
                bookingOrder.setServiceStatus(BookingServiceStatus.PENDING.getCode());
            }
        } else {
            bookingOrder.setOrderStatus(BookingOrderStatus.CONFIRM.getValue());
        }

        bookingOrder.setUuidAccountStaff(request.getUuidAccountStaff());
        bookingOrder.setInvoiceNumber(request.getInvoiceNumber());
        bookingOrder.setUpdatedAt(LocalDateTime.now());

        this.saveBookingOrderInvoice(bookingOrder,request);
        bookingOrderRepository.save(bookingOrder);
        return new ResponseObject(ErrorCode.SUCCESS.toString(), ErrorCode.SUCCESS.toString(), true);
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
                    LocalDateTime vnLocal = files.getCreatedAt()
                            .atOffset(ZoneOffset.UTC)
                            .atZoneSameInstant(ZoneId.of("Asia/Ho_Chi_Minh"))
                            .toLocalDateTime();
                    fileBookingOrderView.setCreatedAt(vnLocal);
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
        BookingOrderModeExcel mode = this.parseMode(request.getMode());
        Map<String, String> mapMerchantName = new HashMap<>();
        Map<String, String> mapUserName = new HashMap<>();
        boolean isAdminMerchant = Constant.Account.ADMIN_MERCHANT.equals(typeRole);
        boolean isStaffInternal = Constant.Account.STAFF_INTERNAL.equals(typeRole);

        String fileName = "Danh_sach_don_hang_" + LocalDateTime.now().getSecond();
        String encodedFilename = URLEncoder.encode(fileName.toUpperCase(Locale.ROOT) + ".xlsx", StandardCharsets.UTF_8);

        try (Workbook workbook = new Workbook(out, "Booking Orders", "1.0")) {
            Worksheet sheet = workbook.newWorksheet(fileName);
            writeHeader(sheet, isAdminMerchant, isStaffInternal);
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
            writeHeaderCell(sheet, col, "Nhân viên");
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
            sheet.value(row, col, mapUserName.getOrDefault(data.getUuidAccountStaff(), ""));
        }
    }

    private BookingOrderModeExcel parseMode(String mode) {
        try {
            return BookingOrderModeExcel.valueOf(mode);
        } catch (Exception e) {
            throw new NVException("Mode không đúng định dạng " + mode);
        }
    }

    private void saveBookingOrderInvoice(BookingOrder bookingOrder, ConfirmBookingOrderForm request) {
        Invoice bookingOrderInvoice = invoiceRepository.findByOrderCode(bookingOrder.getOrderCode());
        if (StringUtils.hasText(request.getInvoiceNumber())) {
            if (bookingOrderInvoice == null) {
                bookingOrderInvoice = new Invoice();
                bookingOrderInvoice.setOrderCode(bookingOrder.getOrderCode());
                bookingOrderInvoice.setInvoiceStatus(InvoiceStatus.PENDING.getValue());
                bookingOrderInvoice.setCreatedAt(LocalDateTime.now());

            } else {
                bookingOrderInvoice.setInvoiceStatus(StringUtils.hasText(bookingOrder.getInvoiceNumber()) ? 1 : 0);
                bookingOrderInvoice.setUpdatedAt(LocalDateTime.now());
            }
            invoiceRepository.save(bookingOrderInvoice);
        }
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
            if (Boolean.TRUE.equals(isValid)) {
                throw new NVException(ErrorCode.THE_ORDER_ALREADY_HAS_A_TICKET_FILE);
            }

            Map<String, Object> moreInfo = bookingOrder.getMoreInfo();
            Map<String, Object> cancelInfo = new HashMap<>();
            cancelInfo.put(Constant.KeyAvailable.REASON, request.getReasonCancel());
            cancelInfo.put(Constant.KeyAvailable.REQUEST_DATE, now);
            cancelInfo.put(Constant.KeyAvailable.TYPE, "Sentrip");
            cancelInfo.put(Constant.KeyAvailable.ID_USER_REQUEST, uuid);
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

            List<String> orderCodes = bookingOrders.stream().map(BookingOrder::getOrderCode).toList();
            List<BookingOrderMerchant> orderMerchants = bookingOrderMerchantRepository.findBookingOrderMerchantByOrderCodeIn(orderCodes);

            List<String> orderCodeMerchant = orderMerchants.stream().map(BookingOrderMerchant::getCode).toList();
            if (ObjectUtils.isEmpty(orderMerchants) || orderMerchants.size() < ids.size()) {
                List<BookingOrder> orders = bookingOrders.stream()
                        .filter(bookingOrder -> !orderCodeMerchant.contains(bookingOrder.getOrderCode()))
                        .toList();
                List<BookingOrderMerchant> bookingOrderMerchantTour = orders.stream()
                    .map(bookingOrder -> {
                        BookingOrderMerchant bookingOrderMerchant = new BookingOrderMerchant();
                        LocalDateTime now = LocalDateTime.now();
                        bookingOrderMerchant.setOrderCode(List.of(bookingOrder.getOrderCode()));
                        bookingOrderMerchant.setCode(Utils.generateTTNBCode());
                        bookingOrderMerchant.setPartnerCode(bookingOrder.getPartnerCode());
                        bookingOrderMerchant.setTotalPrice(bookingOrder.getTotalPrice());
                        bookingOrderMerchant.setTotalPriceUser(bookingOrder.getPaymentAmount());
                        bookingOrderMerchant.setStatus(PaymentStatus.PENDING.getValue());
                        bookingOrderMerchant.setCreatedAt(now);
                        bookingOrderMerchant.setUpdatedAt(now);
                        List<CreateBookingForm.Order> orderBook = objectMapper.convertValue(bookingOrder.getMoreInfo().get(Constant.KeyAvailable.ORDERS), new TypeReference<>() {});

                        BigDecimal totalPaymentMerchant = orderBook.stream().map(o -> {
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

                            bookingOrderMerchant.setTotalPriceMerchant(totalPaymentMerchant);
                            return bookingOrderMerchant;
                        }).toList();
                bookingOrderMerchantRepository.saveAll(bookingOrderMerchantTour);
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
