package com.nv.bookingservice.service.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.BaseFont;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import com.itextpdf.text.pdf.draw.LineSeparator;
import com.nv.bookingservice.api.forms.NotificationForm;
import com.nv.bookingservice.api.forms.dto.ObjectPriceDto;
import com.nv.bookingservice.api.forms.ticket.*;
import com.nv.bookingservice.api.view.CartView;
import com.nv.bookingservice.api.view.PaymentGatewayView;
import com.nv.bookingservice.api.view.product.PackageSurchargeView;
import com.nv.bookingservice.api.view.product.ProductTypeView;
import com.nv.bookingservice.api.view.productPackage.BookingDeadline;
import com.nv.bookingservice.api.view.ticket.BookingDetailView;
import com.nv.bookingservice.api.view.ticket.CreateBookingView;
import com.nv.bookingservice.api.view.ticket.TicketBookingDetailView;
import com.nv.bookingservice.api.view.ticket.TicketView;
import com.nv.bookingservice.api.view.user.UserInfo;
import com.nv.bookingservice.api.view.user.UserMerchantInfoRes;
import com.nv.bookingservice.api.view.user.UsersInfoView;
import com.nv.bookingservice.infrastructure.config.ApplicationConfig;
import com.nv.bookingservice.infrastructure.constants.BookingOrderStatus;
import com.nv.bookingservice.infrastructure.constants.Constant;
import com.nv.bookingservice.infrastructure.constants.ErrorCode;
import com.nv.bookingservice.infrastructure.constants.PaymentStatus;
import com.nv.bookingservice.infrastructure.exception.NVException;
import com.nv.bookingservice.infrastructure.ezcloud.payload.request.CancelBookingRequest;
import com.nv.bookingservice.infrastructure.ezcloud.payload.request.ConfirmPaymentRequest;
import com.nv.bookingservice.infrastructure.ezcloud.payload.request.CreateBookingRequest;
import com.nv.bookingservice.infrastructure.ezcloud.payload.request.HandleResultRequest;
import com.nv.bookingservice.infrastructure.ezcloud.payload.response.CreateBookingResponse;
import com.nv.bookingservice.infrastructure.object.JwtUser;
import com.nv.bookingservice.infrastructure.proxy.EzCloudProxy;
import com.nv.bookingservice.infrastructure.proxy.FileProxy;
import com.nv.bookingservice.infrastructure.proxy.PaymentProxy;
import com.nv.bookingservice.infrastructure.proxy.UserProxy;
import com.nv.bookingservice.infrastructure.rabbitmq.producer.RabbitMqProducer;
import com.nv.bookingservice.infrastructure.rabbitmq.producer.SendFileTransferProducer;
import com.nv.bookingservice.infrastructure.vntrip.constants.BookingType;
import com.nv.bookingservice.model.MailTemplate;
import com.nv.bookingservice.model.MessageTemplate;
import com.nv.bookingservice.model.PartnerMapping;
import com.nv.bookingservice.model.TicketSite;
import com.nv.bookingservice.model.document.BookingOrder;
import com.nv.bookingservice.model.document.Cart;
import com.nv.bookingservice.model.document.FileBookingOrder;
import com.nv.bookingservice.model.document.PaymentLog;
import com.nv.bookingservice.model.product.Product;
import com.nv.bookingservice.model.product.ProductGroupPackageSchedule;
import com.nv.bookingservice.model.product.ProductPackageInfoSchedule;
import com.nv.bookingservice.model.product.ProductPolicies;
import com.nv.bookingservice.repositories.*;
import com.nv.bookingservice.repositories.nosql.BookingOrderRepository;
import com.nv.bookingservice.repositories.product.*;
import com.nv.bookingservice.service.*;
import com.nv.bookingservice.service.ezcloud.TicketItemValidatorService;
import com.nv.bookingservice.service.mapper.OrderMapper;
import com.nv.bookingservice.service.order.SysBookingOrderService;
import com.nv.bookingservice.utils.*;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.bson.types.ObjectId;
import org.jsoup.Jsoup;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * @author Tieppv
 * @date 10/22/2025 - 5:10 AM
 * Description:
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class TicketBookingServiceImpl implements TicketBookingService {
    private final EzCloudProxy ezCloudProxy;
    private final ModelMapper mapper;
    private final BookingOrderRepository bookingOrderRepository;
    private final PaymentProxy paymentProxy;
    private final JwtUserService jwtUserService;
    private final PartnerMappingRepository partnerMappingRepository;
    private final TicketSiteRepository ticketSiteRepository;
    private final CartService cartService;
    private final PaymentLogRepository paymentLogRepository;
    private final TicketItemValidatorService ticketItemValidatorService;
    private final CartRepository cartRepository;
    private final MailService mailService;
    private final FileService fileService;
    private final SysBookingOrderService sysBookingOrderService;
    private final SendFileTransferProducer fileTransferProducer;
    private final MailTemplateRepository mailTemplateRepository;
    private final FileProxy fileProxy;
    private final ApplicationConfig applicationConfig;
    private final RabbitMqProducer rabbitMqProducer;
    private final UserProxy userProxy;
    private final ObjectMapper objectMapper;

    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss");
    private static final DateTimeFormatter formatter2 = DateTimeFormatter.ofPattern("HH:mm dd/MM/yyyy");
    private static final DateTimeFormatter formatter4 = DateTimeFormatter.ofPattern("d/M/yyyy");
    private static final DateTimeFormatter formatter5 = DateTimeFormatter.ofPattern("HH:mm - dd/MM/yyyy");
    private static final DecimalFormat df = new DecimalFormat("#,###");
    private final ModelMapper modelMapper;
    private final ProductRepository productRepository;
    private final NotificationService notificationService;
    private final PaymentService paymentService;
    private final ProductPackageProgramRepository productPackageProgramRepository;
    private final MessageTemplateRepository messageTemplateRepository;
    private final ObjectPriceRepository objectPriceRepository;
    private final ProductGroupPackageScheduleRepository productGroupPackageScheduleRepository;
    private final ProductPackageRepository productPackageRepository;

    @Override
    public List<PaymentGatewayView> getPaymentMethods(String langCode) {
        String token = jwtUserService.getTokenFromRequest();
        return paymentProxy.getPaymentGateway(token, langCode);
    }

    @Override
    @Transactional
    public CreateBookingView createBooking(CreateBookingForm form, Boolean isFromCart, HttpServletRequest servletRequest) {
        try {
            String langCode = servletRequest.getHeader("langCode");
            langCode = StringUtils.defaultIfBlank(langCode, "vi");
            CreateBookingView createBookingView = new CreateBookingView();
            JwtUser user = jwtUserService.getUser();
            String orderCode = generateOrderCode();
            if (!form.getType().equals(Constant.ProductType.TICKET)) {
                return createBookProduct(user, form, isFromCart, orderCode, langCode);
            }
            ticketItemValidatorService.validateTicketRequest(form.getSiteId(),
                    form.getCheckInDate(), form.getTickets(), form.getTotalAmount(), form.getPaymentAmount());

            CreateBookingRequest request = mapper.map(form, CreateBookingRequest.class);
            request.setPaymentMethod("TRANSFER");
            request.setPaymentGatewayCode(null);

            BookingOrder bookingOrder = createBookingOrder(user.getId(), orderCode, form);
            bookingOrder.setPartnerCode("EZCLOUD");
            Map<String, Object> moreInfo = createInfoTicket(form, bookingOrder);

            bookingOrder.setMoreInfo(moreInfo);

            //Markup Price
            float markUpPrice = Float.parseFloat(applicationConfig.getEzMarkupPricePercent());
            if (markUpPrice > 0) {
                BigDecimal totalAmount = request.getTotalAmount();
                BigDecimal paymentAmount = request.getPaymentAmount();
                totalAmount = PriceUtils.removeMakeupPrice(totalAmount, applicationConfig.getEzMarkupPricePercent());
                paymentAmount = PriceUtils.removeMakeupPrice(paymentAmount, applicationConfig.getEzMarkupPricePercent());
                request.setTotalAmount(totalAmount);
                request.setPaymentAmount(paymentAmount);

                List<CreateBookingForm.Ticket> ticketList = new ArrayList<>();
                request.getTickets().forEach(ticket -> {
                    BigDecimal price = ticket.getPrice();
                    price = PriceUtils.removeMakeupPrice(price, applicationConfig.getEzMarkupPricePercent());
                    ticket.setPrice(price);
                    ticketList.add(ticket);
                });
                request.setTickets(ticketList);
            }

            CreateBookingResponse response = ezCloudProxy.createBooking(request);
            if (response == null || response.getResCode() != 0) {
                throw new NVException(response != null ? response.getMessage() : ErrorCode.CREATE_PARTNER_ORDER_ERROR.toString());
            }

            if (Boolean.FALSE.equals(isFromCart)) {
                createBookingView.setPaymentData(paymentService.createPaymentInfo(form, orderCode, user.getId(),
                        user.getUsername(), false));
            }
            createBookingView.setOrderCode(bookingOrder.getOrderCode());
            createBookingView.setBookingCode(response.getBookingCode());
            bookingOrder.setPartnerOrderCode(response.getBookingCode());

            LocalDateTime now = LocalDateTime.now();

            bookingOrder.setPaymentDeadline(now.plusDays(1));
            bookingOrder.setCancelAvailableAt(now.plusMinutes(16));
            bookingOrderRepository.save(bookingOrder);

            //Send Mail
            mailService.sendMailOrderTicketCreated(buildEmailContent(bookingOrder, form.getTickets()));
            return createBookingView;
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            boolean originalResolved = (e instanceof NVException nvException) && nvException.isResolvedMessage();
            throw new NVException(e.getMessage(), originalResolved);
        }
    }

    private CreateBookingView createBookProduct(JwtUser user, CreateBookingForm form, Boolean isFromCart, String orderCode, String langCode) {
        if (Boolean.FALSE.equals(form.getIsConfirm())) {
            throw new NVException(ErrorCode.IS_CONFIRM_REQUIRED);
        }
        CreateBookingView createBookingView = new CreateBookingView();

        validCreateOrder(form, langCode);
        BookingOrder bookingOrder = createBookingOrder(user.getId(), orderCode, form);

        bookingOrderRepository.save(bookingOrder);

        // giữ order để check nếu user ko thanh toán trong vòng 30p, sau 30p thì cập nhật trạng thái hủy order
        rabbitMqProducer.holdOrderPaymentToQueue(orderCode);

        if (Boolean.FALSE.equals(isFromCart)) {
            String className = this.getClass().getSimpleName();
            String methodName = Thread.currentThread().getStackTrace()[1].getMethodName();
            if (form.getCoupons() != null && !form.getCoupons().isEmpty()) {
                BigDecimal currentAmount = form.getTotalAmount();

                for (CreateBookingForm.Coupon coupon : form.getCoupons()) {
                    BigDecimal discount = PriceUtils.getDiscount(coupon, currentAmount);
                    currentAmount = currentAmount.subtract(discount);
                }
                form.setPaymentAmount(currentAmount);
                bookingOrder.setPaymentAmount(currentAmount);
                bookingOrderRepository.save(bookingOrder);
            }
            createBookingView.setPaymentData(paymentService.createPaymentInfo(form, orderCode, user.getId(),
                    user.getUsername(), false));
            //gửi mail tới user
            MailTemplate mailTemplate = mailTemplateRepository.findByCode("PAYMENT_PENDING");
            mailService.sendMailPaymentOrder(mailTemplate, buildEmailProduct(bookingOrder, form.getOrders(), true));
            notificationService.sendExternalNotification(NotificationForm.builder()
                    .type(Constant.NotificationTypeSystem.CLIENT)
                    .userId(user.getId())
                    .orderCode(bookingOrder.getOrderCode())
                    .code(Constant.NotificationCode.USER_CREATE_ORDER_SUCCESS)
                    .info(String.join(" - ", List.of(methodName, className)))
                    .build());
        }
        createBookingView.setOrderCode(orderCode);
        return createBookingView;
    }

    private void validCreateOrder(CreateBookingForm form, String langCode) {
        LocalDate targetDate = LocalDate.now();
        AtomicReference<BigDecimal> price = new AtomicReference<>(BigDecimal.ZERO);
        Set<Long> packageIds = form.getOrders().stream().map(CreateBookingForm.Order::getPackageId).collect(Collectors.toSet());
        List<BookingDeadline> bookingDeadlines = productPackageRepository.findDeadlineBookingById(new ArrayList<>(packageIds));
        Map<Long, BookingDeadline> bookingDeadlineMap = bookingDeadlines.stream().collect(
                Collectors.toMap(BookingDeadline::getProductPackageId, Function.identity())
        );
        for (CreateBookingForm.Order order : form.getOrders()) {
            if (StringUtils.isNotBlank(order.getThumbnail())) {
                order.setThumbnail(order.getThumbnail().replace(applicationConfig.getCdnUrl(), ""));
            }
            BookingDeadline bookingDeadline = bookingDeadlineMap.getOrDefault(order.getPackageId(), null);
            if (bookingDeadline != null && StringUtils.isNotBlank(order.getCheckInDate())) {
                LocalDate checkInDate = LocalDate.parse(order.getCheckInDate(), DateTimeFormatter.ofPattern(Constant.KeyAvailable.YYYY_MM_DD));
                if (checkInDate.isBefore(targetDate.plusDays(bookingDeadline.getTicketBookingDeadline()))) {
                    String message = String.format("Dịch vụ %s có gói %s đã quá hạn đặt dịch vụ. Vui lòng chọn ngày sử dụng dịch vụ", order.getProductName(), order.getPackageName());
                    throw new NVException(message, true);
                }
            }
        }
        price.set(checkAvailableQuantityOrder(null, price.get(), form.getOrders(), langCode, true));
        if (form.getTotalAmount().compareTo(price.get()) != 0) {
            log.error("Số tiền không khớp: totalPrice: {} - requestTotalPrice: {}", price.get(), form.getTotalAmount());
            throw new NVException(ErrorCode.PAYMENT_AMOUNT_NOT_MATCH);
        }
    }

    private BigDecimal checkAvailableQuantityOrder(BookingOrder order, BigDecimal price, List<CreateBookingForm.Order> orderBooks, String langCode, Boolean isCreateOrder) {
        Set<KeyObjectPrice> keyObjectPrices = orderBooks.stream().map(o -> buildKeyObjectPrice(o.getProductId(), o.getPackageId(), o.getCheckInDate())).collect(Collectors.toSet());
        if (keyObjectPrices.isEmpty()) {
            log.error("Lỗi data đầu vào: {} | {}", order.getOrderCode(), orderBooks);
            throw new NVException(ErrorCode.SYSTEM_BUSY);
        }
        List<ObjectPriceDto> objectPrices = new ArrayList<>();
        for (KeyObjectPrice key : keyObjectPrices){
            List<ObjectPriceDto> objectPriceDb = productPackageProgramRepository.findByProductIdAndProductPackageIdContainingAndStatus(key.productId, key.productPackageId, LocalDate.parse(key.checkInDate), List.of(2), null);
            if (objectPriceDb.isEmpty()) {
                throw new NVException(ErrorCode.PRODUCT_DATA_CHANGED.toString());
            }
            objectPrices.addAll(objectPriceDb);
        }
        Map<Long, List<ObjectPriceDto>> objectPriceMap = objectPrices.stream().collect(Collectors.groupingBy(ObjectPriceDto::getObjectId));

        // nếu tạo mới order thì check số lượng vé tối đa trong request đối với loại tour
        // còn lại validate số lượng vé được đặt với số vé còn lại trong kho đối với mỗi loại đối tượng được áp dụng vào reqest
        if (Boolean.TRUE.equals(isCreateOrder)) {
            for (CreateBookingForm.Order orderBook : orderBooks) {
                int quantityTicketCheck = orderBook.getTickets().stream().mapToInt(CreateBookingForm.Ticket::getQuantity).sum();
                if (!List.of(Constant.ProductType.TICKET, Constant.ProductType.SPA).contains(orderBook.getProductType().getCode()) && quantityTicketCheck > 9)
                    throw new NVException(ErrorCode.QUANTITY_TICKET_EXCEEDED);
                int quantity = 0;
                for (CreateBookingForm.Ticket ticket : orderBook.getTickets()) {
                    String message;
                    ObjectPriceDto objectPrice = objectPriceMap.getOrDefault(ticket.getIdClassify(), new ArrayList<>())
                            .stream().filter(o -> o.getProductPackageId().equals(orderBook.getPackageId())).findFirst().orElse(null);
                    if (objectPrice == null) throw new NVException(ErrorCode.OBJECT_PRICE_NOT_FOUND.toString());
                    if (objectPrice.getQuantity() <= 0) {
                        message = messageTemplateRepository.findByCodeAndLanguage(ErrorCode.QUANTITY_TICKET_NOT_ENOUGH.toString(), langCode)
                                .map(MessageTemplate::getMessage)
                                .orElse(ErrorCode.SYSTEM_BUSY.toString());
                        message = message.formatted(objectPrice.getObjectName()).toLowerCase(Locale.ROOT);
                        throw new NVException(message, true);
                    }
                    if (objectPrice.getQuantity() - ticket.getQuantity() < 0) {
                        message = messageTemplateRepository.findByCodeAndLanguage(ErrorCode.QUANTITY_TICKET_NOT_ENOUGH.toString(), langCode)
                                .map(MessageTemplate::getMessage)
                                .orElse(ErrorCode.SYSTEM_BUSY.toString());
                        message = message.formatted(objectPrice.getObjectName()).toLowerCase(Locale.ROOT);
                        throw new NVException(message, true);
                    }
                    price = price.add(ticket.getPrice().multiply(BigDecimal.valueOf(ticket.getQuantity())));
                    quantity += ticket.getQuantity();
                }
                if (!CollectionUtils.isEmpty(orderBook.getSurcharges())) {
                    int finalQuantity = quantity;
                    BigDecimal surchargeTotal = orderBook.getSurcharges().stream()
                            .map(s -> s.getPrice().multiply(BigDecimal.valueOf(finalQuantity)))
                            .reduce(BigDecimal.ZERO, BigDecimal::add);

                    price = price.add(surchargeTotal);
                }
            }
        } else {
            boolean checkLimitQuantityTicket = false;
            List<Map<String, Object>> data = new ArrayList<>();
            for (CreateBookingForm.Order orderBook : orderBooks) {
                for (CreateBookingForm.Ticket ticket : orderBook.getTickets()) {
                    ObjectPriceDto objectPrice = objectPriceMap.getOrDefault(ticket.getIdClassify(), new ArrayList<>())
                            .stream().filter(o -> o.getProductPackageId().equals(orderBook.getPackageId())).findFirst().orElse(null);
                    if (objectPrice == null || objectPrice.getQuantity() <= 0 || objectPrice.getQuantity() - ticket.getQuantity() < 0) {
                        checkLimitQuantityTicket = true;
                        continue;
                    }
                    Map<String, Object> dataMap = new HashMap<>();
                    dataMap.put("id", objectPrice.getId());
                    dataMap.put("quantity", ticket.getQuantity());
                    dataMap.put("objectId", ticket.getIdClassify());
                    data.add(dataMap);
                }
            }
            MailTemplate mailTemplate;
            if (Boolean.TRUE.equals(checkLimitQuantityTicket)) {
                mailTemplate = mailTemplateRepository.findByCode("ADMIN_CANCEL");
                order.setOrderStatus(BookingOrderStatus.CANCELED.getValue());
                notificationService.sendExternalNotification(NotificationForm.builder()
                        .type(Constant.NotificationTypeSystem.CLIENT)
                        .code(Constant.NotificationCode.SENTRIP_USER_CANCELED)
                        .userId(order.getUserId())
                        .orderCode(order.getBookingOrder())
                        .reason("Số lượng vé không đủ cho đơn hàng của bạn")
                        .build());
            } else {
                String className = this.getClass().getSimpleName();
                String methodName = Thread.currentThread().getStackTrace()[1].getMethodName();
                notificationService.sendExternalNotification(NotificationForm.builder()
                        .type(Constant.NotificationTypeSystem.CLIENT)
                        .code(Constant.NotificationCode.USER_PAYMENT_ORDER_SUCCESS)
                        .userId(order.getUserId())
                        .orderCode(order.getOrderCode())
                        .info(String.join(" - ", List.of(className, methodName)))
                        .build());

                for (Map<String, Object> entry : data) {
                    int update = objectPriceRepository.decreaseReserved((Long) entry.get("id"), (Integer) entry.get("quantity"), (Long) entry.get("objectId"));
                    if (update > 0) {
                        log.info("trừ đơn hàng thành công");
                    }
                }
                order.setUpdatedAt(LocalDateTime.now());
                bookingOrderRepository.save(order);

                // lấy template gửi mail cho user thanh toán thành công
                mailTemplate = mailTemplateRepository.findByCode("PAYMENT_SUCCESS");
                // gửi mail cho nhà bán có đơn mới cần xcas nhận
                findUserToolNotificationRecipient(List.of(order), order.getOrderCode(), className, methodName, false,
                        Constant.NotificationCode.ADMIN_ORDER_MERCHANT_CONFIRM, Constant.NotificationCode.MERCHANT_ORDER_CONFIRM_REQUEST);
            }
            mailService.sendMailPaymentOrder(mailTemplate, buildEmailProduct(order,
                    objectMapper.convertValue(order.getMoreInfo().get(Constant.KeyAvailable.ORDERS), new TypeReference<>() {}), true));
        }
        return price;
    }

    private Map<String, Object> createInfoTicket(CreateBookingForm request, BookingOrder bookingOrder) {
        Map<String, Object> moreInfo = new HashMap<>();
        moreInfo.put(Constant.KeyAvailable.SITE_ID, request.getSiteId());
        moreInfo.put("currency", request.getCurrency());
        moreInfo.put("bookingName", request.getBookingName());
        moreInfo.put("note", request.getNote());
        moreInfo.put(Constant.KeyAvailable.CUSTOMER_KEY, request.getCustomer());
        moreInfo.put(Constant.KeyAvailable.TICKET_LIST, request.getTickets());
        moreInfo.put(Constant.KeyAvailable.IS_SUED_TICKET, Boolean.FALSE);
        moreInfo.put("requestInvoice", request.getRequestInvoice());

        int totalTicketQuantity = request.getTickets().stream()
                .mapToInt(t -> t.getQuantity() != null ? t.getQuantity() : 0)
                .sum();
        moreInfo.put("ticketQuantity", totalTicketQuantity);

        if (Boolean.TRUE.equals(request.getRequestInvoice())) {
            moreInfo.put("invoice", request.getInvoice());
        }
        moreInfo.put(Constant.KeyAvailable.COUPONS, request.getCoupons());

        PartnerMapping mapping = partnerMappingRepository
                .findByPartnerEntityIdAndLocalEntityType(request.getSiteId().longValue(), Constant.KeyAvailable.TICKET_SITE);

        Long localEntityId = Optional.ofNullable(mapping)
                .map(PartnerMapping::getLocalEntityId)
                .orElse(null);

        if (localEntityId != null) {
            TicketSite ticketSite = ticketSiteRepository.findById(localEntityId).orElse(null);
            if (ticketSite != null) {
                bookingOrder.setOrderName("Vé khu vui chơi " + ticketSite.getName());
                moreInfo.put("siteName", ticketSite.getName());
                moreInfo.put(Constant.KeyAvailable.CHECK_IN_DATE, request.getCheckInDate());
                moreInfo.put("address", ticketSite.getAddress() + ", " + ticketSite.getDistrict()
                        + ", " + ticketSite.getCity() + ", " + ticketSite.getCountry());
                moreInfo.put("image", ticketSite.getAvatar() != null ?
                        ticketSite.getAvatar() : ticketSite.getThumbList().getFirst());
                long bookingCount = ObjectUtils.defaultIfNull(ticketSite.getBookingCount(), 0L);
                ticketSite.setBookingCount(bookingCount + 1);
                ticketSiteRepository.save(ticketSite);
            }
        }
        return moreInfo;
    }

    private Map<String, Object> createInfoTicketProduct(CreateBookingForm request, BookingOrder bookingOrder) {
        Map<String, Object> moreInfo = new HashMap<>();

        CreateBookingForm.Customer customer = request.getCustomer();
        customer.setPhone(Utils.formatPhone(customer.getPhone()));

        moreInfo.put(Constant.KeyAvailable.CUSTOMER_KEY, customer);
        moreInfo.put(Constant.KeyAvailable.TICKET_LIST, request.getTickets());
        moreInfo.put(Constant.KeyAvailable.ORDERS, request.getOrders());
        moreInfo.put(Constant.KeyAvailable.IS_SUED_TICKET, Boolean.FALSE);
        moreInfo.put("requestInvoice", request.getRequestInvoice());

        int totalTicketQuantity = request.getOrders().stream().flatMap(order -> order.getTickets().stream())
                .mapToInt(t -> t.getQuantity() != null ? t.getQuantity() : 0)
                .sum();
        moreInfo.put("ticketQuantity", totalTicketQuantity); // số vé thực tế của order

        if (Boolean.TRUE.equals(request.getRequestInvoice())) {
            moreInfo.put("invoice", request.getInvoice());
        }
        moreInfo.put(Constant.KeyAvailable.COUPONS, request.getCoupons());

        if (!request.getType().equals(Constant.ProductType.TICKET)) {
            Product product = productRepository.findById(request.getOrders().getFirst().getProductId())
                    .orElseThrow(
                            () -> new NVException(ErrorCode.PRODUCT_DATA_CHANGED)
                    );
            if (product != null) {
                UsersInfoView usersInfoViews = userProxy.getUsers(Collections.singletonList(product.getCreatedBy())).getFirst();
                bookingOrder.setPartnerCode(usersInfoViews.getUuidMerchant());
                product.setBookingCount(product.getBookingCount() != null ? product.getBookingCount() + 1 : 1);
                productRepository.save(product);
            }
        }

        return moreInfo;
    }

    private BookingOrder createBookingOrder(Long userId, String orderCode, CreateBookingForm form) {
        BookingOrder bookingOrder = new BookingOrder();
        bookingOrder.setUserId(userId);
        bookingOrder.setOrderCode(orderCode);
        bookingOrder.setOrderStatus(BookingOrderStatus.AWAIT_CONFIRM.getValue());
        bookingOrder.setPaymentStatus(PaymentStatus.PENDING.getValue());
        bookingOrder.setOrderType(form.getType());
        bookingOrder.setTotalPrice(form.getTotalAmount());
        bookingOrder.setChannel(form.getChannel());
        bookingOrder.setPaymentAmount(form.getPaymentAmount());
        bookingOrder.setPaymentMethod(form.getPaymentMethod());
        bookingOrder.setPaymentGateway(form.getPaymentGatewayCode());
        bookingOrder.setGroup(form.getGroup());
        bookingOrder.setCreatedAt(LocalDateTime.now());

        Map<String, Object> moreInfo = createInfoTicketProduct(form, bookingOrder);
        moreInfo.put(Constant.KeyAvailable.COUPONS, form.getCoupons());
        bookingOrder.setMoreInfo(moreInfo);

        return bookingOrder;
    }

    @Override
    public TicketBookingDetailView getDetail(String bookingCode, String customerEmail, String orderCode, String langCode) {
        if (StringUtils.isNotBlank(orderCode)) {
            BookingOrder bookingOrder = bookingOrderRepository.findByOrderCode(orderCode);
            if (bookingOrder != null) {
                bookingCode = bookingOrder.getPartnerOrderCode();
                CreateBookingForm.Customer customer = Optional.ofNullable(bookingOrder.getMoreInfo().get(Constant.KeyAvailable.CUSTOMER_KEY))
                        .map(value -> objectMapper.convertValue(value, CreateBookingForm.Customer.class))
                        .orElse(null);
                assert customer != null;
                customerEmail = customer.getEmail();
            }
        }

        return ezCloudProxy.getTicketBookingDetail(bookingCode, customerEmail, langCode);
    }

    @Override
    public BookingDetailView getDetail(String code, String langCode) {
        PaymentLog paymentLog = paymentLogRepository.findByOrders(code);
        if (paymentLog == null) {
            throw new NVException(ErrorCode.PAYMENT_NOT_FOUND);
        }
        BookingDetailView bookingDetailView = new BookingDetailView();
        bookingDetailView.setPaymentAmount(paymentLog.getTotalPrice());
        List<BookingOrder> bookingOrders = bookingOrderRepository.findAllByOrderCodeIn(paymentLog.getOrders());
        List<BookingDetailView.OrderCard> orderCards = bookingOrders.stream().map(bookingOrder -> {

            List<CreateBookingForm.Order> orders = objectMapper.convertValue(bookingOrder.getMoreInfo().get(Constant.KeyAvailable.ORDERS), new TypeReference<>() {});
            CreateBookingForm.Order order = orders.getFirst();
            Map<Long, List<CreateBookingForm.Ticket>> ticketGroup = order.getTickets().stream().collect(Collectors.groupingBy(CreateBookingForm.Ticket::getIdClassify));

            List<BookingDetailView.Ticket> tickets = ticketGroup.entrySet().stream().map(tg -> {
                BookingDetailView.Ticket ticket = new BookingDetailView.Ticket();
                ticket.setIdClassify(tg.getKey());
                ticket.setQuantity(tg.getValue().stream().mapToInt(CreateBookingForm.Ticket::getQuantity).sum());
                ticket.setClassify(tg.getValue().getFirst().getClassify());
                ticket.setPrice(tg.getValue().getFirst().getPrice());
                return ticket;
            }).toList();

            double discountAmount = 0D;
            List<CreateBookingForm.Coupon> coupons = objectMapper.convertValue(bookingOrder.getMoreInfo().get(Constant.KeyAvailable.COUPONS), new TypeReference<>() {});
            if (coupons != null && !coupons.isEmpty()) {
                discountAmount = 0D;
            }

            return BookingDetailView.OrderCard.builder()
                    .productId(order.getProductId())
                    .productName(order.getProductName())
                    .thumbnail(applicationConfig.getCdnUrl() + order.getThumbnail())
                    .orderCode(bookingOrder.getOrderCode())
                    .productPackageId(order.getPackageId())
                    .productPackageName(order.getPackageName())
                    .checkInDate(order.getCheckInDate())
                    .tickets(tickets)
                    .surcharges(order.getSurcharges())
                    .discountAmount(discountAmount)
                    .totalAmount(bookingOrder.getTotalPrice())
                    .build();
        }).toList();
        bookingDetailView.setOrders(orderCards);
        return bookingDetailView;
    }

    // BUSINESS RULE: hàm xử lý đơn hàng khi
    // 1. user ko thanh toán
    // 2. user thanh toán nhưng merchant ko xác nhận xử lý đơn
    @Override
    public void cancelBooking(CancelBookingRequest request) {
        LocalDateTime now = LocalDateTime.now();
        String className = this.getClass().getSimpleName();
        String methodName = Thread.currentThread().getStackTrace()[1].getMethodName();
        if (request.getType().equals(Constant.ProductType.TICKET)) {
            ezCloudProxy.cancelBooking(request);
        } else {
            PaymentLog paymentLog = paymentLogRepository.findByOrders(request.getOrderCode());
            if (paymentLog == null || !Objects.equals(paymentLog.getStatus(), PaymentStatus.PENDING.getValue())) {
                return;
            }
            List<BookingOrder> bookingOrders = bookingOrderRepository.findAllByOrderCodeIn(paymentLog.getOrders());
            boolean isPayment = false;
            if (bookingOrders != null && !bookingOrders.isEmpty()) {
                for (BookingOrder o : bookingOrders) {
                    o.setOrderStatus(BookingOrderStatus.CANCELED.getValue());
                    if (o.getPaymentStatus().equals(PaymentStatus.SUCCESS.getValue())) {
                        isPayment = true;
                        o.setPaymentStatus(PaymentStatus.AWAIT_REFUNDED.getValue());
                        sysBookingOrderService.saveBookingOrderCustomer(o, now);
                    } else {
                        paymentLog.setStatus(PaymentStatus.CANCELED.getValue());
                        paymentLogRepository.save(paymentLog);
                    }
                    Map<String, Object> moreInfo = o.getMoreInfo();
                    Map<String, Object> cancelInfo = new HashMap<>();
                    cancelInfo.put(Constant.KeyAvailable.REQUEST_DATE, LocalDateTime.now());
                    cancelInfo.put(Constant.KeyAvailable.TYPE, applicationConfig.getTypeCancelOrder());
                    moreInfo.put("cancel_info", cancelInfo);
                    o.setMoreInfo(moreInfo);
                }
                bookingOrderRepository.saveAll(bookingOrders);
                String orderCode = bookingOrders.stream().map(BookingOrder::getOrderCode)
                        .collect(Collectors.joining(", "));

                if (isPayment) {
                    notificationService.sendExternalNotification(NotificationForm.builder()
                            .type(Constant.NotificationTypeSystem.CLIENT)
                            .code(Constant.NotificationCode.BOOKING_CANCELLED_CONFIRM_TIMEOUT)
                            .userId(bookingOrders.getFirst().getUserId())
                            .orderCode(orderCode)
                            .info(String.join(" - ", List.of(className, methodName)))
                            .build());
                } else {
                    // bắn noti để FE cập nhật UI user
                    notificationService.sendExternalNotification(NotificationForm.builder()
                            .type(Constant.NotificationTypeSystem.CLIENT)
                            .code(Constant.NotificationCode.USER_ORDER_EXPIRED)
                            .userId(bookingOrders.getFirst().getUserId())
                            .orderCode(orderCode)
                            .info(String.join(" - ", List.of(className, methodName)))
                            .build());

                    // bắn noti để cho merchant && admin
                    findUserToolNotificationRecipient(bookingOrders, orderCode, className, methodName, true, Constant.NotificationCode.ORDER_EXPIRED_CANCEL, null);
                }
                log.info("Đã cancel order {}, reason: user chưa thanh toán", request.getOrderCode());
            }
        }
    }

    @Override
    public void confirmPayment(BookingOrder order, String orderId, String transactionId, String payDate, Integer status, LocalDateTime paymentDate) {
        if (order == null) {
            return;
        }
        order.setBookingOrder(orderId);
        if (Objects.equals(status, PaymentStatus.SUCCESS.getValue())) {
            order.setPaymentDate(paymentDate);
            order.setPaymentStatus(PaymentStatus.SUCCESS.getValue());
            order.setPaymentTransactionNo(transactionId);

            if (order.getOrderType().equals(BookingType.TICKET.getValue())) {
                ConfirmPaymentRequest request = new ConfirmPaymentRequest();
                request.setBookingCode(order.getPartnerOrderCode());
                request.setAmount(order.getPaymentAmount());
                request.setPaymentMethod("TRANSFER");

                Map<String, Object> moreInfo = order.getMoreInfo();
                CreateBookingForm.Customer customer = Optional.ofNullable(moreInfo.get(Constant.KeyAvailable.CUSTOMER_KEY))
                        .map(value -> objectMapper.convertValue(value, CreateBookingForm.Customer.class))
                        .orElse(null);
                assert customer != null;
                request.setCustomerEmail(customer.getEmail());
                //Ez markup price
                float markUpPrice = Float.parseFloat(applicationConfig.getEzMarkupPricePercent());
                if (markUpPrice > 0) {
                    request.setAmount(PriceUtils.removeMakeupPrice(request.getAmount(), applicationConfig.getEzMarkupPricePercent()));
                }
                ezCloudProxy.confirmPayment(request);
                bookingOrderRepository.save(order);
            } else {
                List<CreateBookingForm.Order> orderBook = objectMapper.convertValue(order.getMoreInfo().get(Constant.KeyAvailable.ORDERS), new TypeReference<>() {});
                checkAvailableQuantityOrder(order,null, orderBook, "vi", false);
            }
        } else {
            String className = this.getClass().getSimpleName();
            String methodName = Thread.currentThread().getStackTrace()[1].getMethodName();
            order.setPaymentStatus(PaymentStatus.FAILED.getValue());
            bookingOrderRepository.save(order);
            notificationService.sendExternalNotification(NotificationForm.builder()
                    .type(Constant.NotificationTypeSystem.CLIENT)
                    .code(Constant.NotificationCode.USER_PAYMENT_ORDER_FAIL)
                    .userId(order.getUserId())
                    .orderCode(order.getOrderCode())
                    .info(String.join(" - ", List.of(className, methodName)))
                    .build());
        }
    }

    public void findUserToolNotificationRecipient(List<BookingOrder> bookingOrders, String orderCode, String className, String methodName,
                                                  Boolean isCombineNotify, String code1, String code2) {
        List<Map<String, Object>> accounts;
        Set<String> uuidMerchants = bookingOrders.stream().map(BookingOrder::getFiles).filter(Objects::nonNull)
                .flatMap(List::stream).map(FileBookingOrder::getUuidAccount).filter(Objects::nonNull).collect(Collectors.toSet());
        if (Boolean.TRUE.equals(isCombineNotify)) {
            accounts = new ArrayList<>(uuidMerchants.stream()
                    .map(uuid -> Map.<String, Object>of("uuid", uuid))
                    .toList());
        } else {
            accounts = new ArrayList<>(uuidMerchants.stream()
                    .map(uuid -> Map.<String, Object>of("uuid", uuid))
                    .toList());
            notificationService.sendExternalNotification(NotificationForm.builder()
                    .type(Constant.NotificationTypeSystem.ADMIN)
                    .code(code2)
                    .accounts(accounts)
                    .orderCode(orderCode)
                    .langCode("vi")
                    .info(String.join(" - ", List.of(className, methodName)))
                    .build());
        }
        List<UserMerchantInfoRes> userAdmins = userProxy.getUserAdmin();
        Set<String> uuidAdminStaffs = bookingOrders.stream().map(BookingOrder::getUuidAccountStaff).filter(StringUtils::isNotBlank).collect(Collectors.toSet());

        accounts.addAll(userAdmins.stream()
                .map(UserMerchantInfoRes::getUuid)
                .filter(StringUtils::isNotBlank)
                .filter(uuid -> !uuidAdminStaffs.contains(uuid))
                .map(uuid -> Map.<String, Object>of("uuid", uuid))
                .toList());
        accounts.addAll(uuidAdminStaffs.stream()
                .map(uuid -> Map.<String, Object>of("uuid", uuid))
                .toList());
        notificationService.sendExternalNotification(NotificationForm.builder()
                .type(Constant.NotificationTypeSystem.ADMIN)
                .code(code1)
                .accounts(accounts)
                .orderCode(orderCode)
                .langCode("vi")
                .info(String.join(" - ", List.of(className, methodName)))
                .build());
    }

    @Override
    public void handleResult(HandleResultRequest request) {
        String event = request.getEvent();
        WebhookDataForm data = objectMapper.convertValue(request.getData(), new TypeReference<>() {
        });
        switch (event) {
            case "TICKET_ISSUED": {
                BookingOrder bookingOrder = bookingOrderRepository.findByPartnerOrderCode(data.getBookingCode());
                if (bookingOrder != null) {
                    bookingOrder.getMoreInfo().put(Constant.KeyAvailable.IS_SUED_TICKET, true);
                    bookingOrderRepository.save(bookingOrder);
                    if (StringUtils.isNotBlank(data.getHashCode())) {
                        mailService.sendMailOrderTicketSuccess(buildEmailSuccessContent(bookingOrder, data.getHashCode()));
                    }
                }
                break;
            }

            case "BOOKING_CANCELLED": {
                if (data.getBookingCode() != null) {
                    BookingOrder bookingOrder = bookingOrderRepository.findByPartnerOrderCode(data.getBookingCode());
                    if (bookingOrder != null && !bookingOrder.getOrderStatus().equals(BookingOrderStatus.CANCELED.getValue())
                            && !bookingOrder.getOrderStatus().equals(BookingOrderStatus.CONFIRM.getValue())) {
                        Map<String, Object> moreInfo = bookingOrder.getMoreInfo();

                        CreateBookingForm.Customer customer = Optional.ofNullable(moreInfo.get(Constant.KeyAvailable.CUSTOMER_KEY))
                                .map(value -> objectMapper.convertValue(value, CreateBookingForm.Customer.class))
                                .orElse(null);

                        bookingOrder.setOrderStatus(BookingOrderStatus.CANCELED.getValue());
                        String reason = "Huỷ bởi đối tác";
                        bookingOrder.getMoreInfo().put("cancelReason", reason);

                        assert customer != null;

                        LocalDateTime cancelTime = LocalDateTime.now();

                        LocalDateTime endTime = cancelTime.plusDays(5);

                        String timeRefund = "từ " + cancelTime.format(formatter4) + " - " + endTime.format(formatter4);

                        bookingOrderRepository.save(bookingOrder);

                        mailService.sendMailOrderTicketCanceled(customer.getName(), customer.getEmail(),
                                bookingOrder.getOrderCode(), reason, timeRefund);
                    }
                }
                break;
            }

            default: {
                log.info("Handled event: {}", event);
            }
        }
    }

    @Override
    public CartView addToCart(AddTicketCartForm request, HttpServletRequest httpRequest) {
        String langCode = httpRequest.getParameter("langCode");
        LocalDate today = LocalDate.now();
        JwtUser user = jwtUserService.getUser();
        Cart cart = cartRepository.findByUserId(user.getId());

        if (!request.getType().equals(Constant.ProductType.TICKET)) {
            return createCart(cart, request, today, StringUtils.isBlank(langCode) ? "vi" : langCode);
        }

        if (cart == null) {
            Cart.Item newItem = createNewItem(request);

            validateTicketLimit(newItem);
            newItem.setUpdatedAt(LocalDateTime.now());

            return cartService.addCart(Collections.singletonList(newItem));
        }

        Cart.Item existedItem = cart.getItems().stream()
                .filter(i -> Objects.equals(i.getMoreInfo().get(Constant.KeyAvailable.SITE_ID), request.getSiteId())
                        && Objects.equals(i.getMoreInfo().get(Constant.KeyAvailable.CHECK_IN_DATE), request.getCheckInDate()))
                .findFirst()
                .orElse(null);

        if (existedItem == null) {
            Cart.Item newItem = createNewItem(request);

            validateTicketLimit(newItem);

            newItem.setUpdatedAt(LocalDateTime.now());

            return cartService.addCart(Collections.singletonList(newItem));
        }

        mergeTickets(existedItem, request);

        validateTicketLimit(existedItem);

        existedItem.setPrice(calculateItemTotal(existedItem));

        existedItem.setUpdatedAt(LocalDateTime.now());


        return cartService.addCart(Collections.singletonList(existedItem));
    }

    @Resource
    private OrderMapper orderMapper;

    private CartView createCart(Cart cart, AddTicketCartForm request, LocalDate today, String langCode) {
        if (cart == null) {
            Cart.Item newItem = createNewItemProduct(request, today, langCode);

            newItem.setUpdatedAt(LocalDateTime.now());

            return cartService.addCart(Collections.singletonList(newItem));
        }

        Cart.Item existedItem = cart.getItems().stream()
                .filter(i -> {
                    CreateBookingForm.Order order =
                            (CreateBookingForm.Order) i.getMoreInfo().get(Constant.KeyAvailable.ORDERS);

                    if (order == null) return false;

                    var req = request.getOrders().getFirst();

                    return Objects.equals(order.getProductId(), req.getProductId())
                            && Objects.equals(order.getPackageId(), req.getPackageId())
                            && Objects.equals(order.getCheckInDate(), req.getCheckInDate())
                            && Objects.equals(order.getHour(), req.getHour());
                })
                .findFirst()
                .orElse(null);

        if (existedItem == null) {
            Cart.Item newItem = createNewItemProduct(request, today, langCode);

            newItem.setUpdatedAt(LocalDateTime.now());

            return cartService.addCart(Collections.singletonList(newItem));
        }
        CreateBookingForm.Order rawList =
                (CreateBookingForm.Order) existedItem.getMoreInfo().get(Constant.KeyAvailable.ORDERS);

        List<CreateBookingForm.Order> existedList = new ArrayList<>(Collections.singleton(rawList));

        for (CreateBookingForm.Order newOrder : request.getOrders()) {
            CreateBookingForm.Order matched = existedList.stream()
                    .filter(t -> Objects.equals(t.getProductId(), newOrder.getProductId())
                            && Objects.equals(t.getPackageId(), newOrder.getPackageId())
                            && Objects.equals(t.getCheckInDate(), newOrder.getCheckInDate()))
                    .findFirst()
                    .orElse(null);

            if (matched != null) {
                List<CreateBookingForm.Ticket> newTickets = newOrder.getTickets();
                List<CreateBookingForm.Ticket> matchedTickets = matched.getTickets();
                List<CreateBookingForm.Ticket> data = new ArrayList<>();
                orderMapper.updateOrder(newOrder, matched);
                for (CreateBookingForm.Ticket newTicket : newTickets) {
                    List<CreateBookingForm.Ticket> tickets = matchedTickets.stream().filter(t -> Objects.equals(t.getIdClassify(), newTicket.getIdClassify())).toList();
                    if (!tickets.isEmpty()) {
                        CreateBookingForm.Ticket ticket = tickets.getFirst();
                        ticket.setQuantity(ticket.getQuantity() + newTicket.getQuantity());
                        ticket.setClassify(newTicket.getClassify());
                        ticket.setPrice(newTicket.getPrice());
                        ticket.setNote(newTicket.getNote());
                        data.add(ticket);
                    } else {
                        data.add(newTicket);
                    }
                }
                matched.setTickets(data);
                existedList = new ArrayList<>(Collections.singleton(matched));
            } else {
                existedList.add(newOrder);
            }
        }
        existedItem.getMoreInfo().put(Constant.KeyAvailable.ORDERS, existedList.getFirst());

        existedItem.setUpdatedAt(LocalDateTime.now());

        return cartService.addCart(Collections.singletonList(existedItem));
    }

    private String generateOrderCode() {
        String orderCode;
        int maxAttempts = 100;
        int attempts = 0;
        do {
            if (attempts++ > maxAttempts) {
                throw new NVException(ErrorCode.CANNOT_GENERATE_ORDER_CODE);
            }
            orderCode = Utils.generateOrderCode("DH");
        } while (Boolean.TRUE.equals(bookingOrderRepository.existsByOrderCode(orderCode)));
        return orderCode;
    }

    private long generateItemId(Integer siteId, String checkInDate) {
        String key = siteId + "|" + (checkInDate == null ? "" : checkInDate);
        return Integer.toUnsignedLong(key.hashCode());
    }

    private Cart.Item createNewItem(AddTicketCartForm request) {
        Cart.Item item = new Cart.Item();
        item.setItemId(new ObjectId(String.valueOf(generateItemId(request.getSiteId(), request.getCheckInDate()))).toHexString());
        item.setType(Constant.KeyAvailable.TICKET);
        item.setQuantity(1);

        Map<String, Object> more = new HashMap<>();
        more.put(Constant.KeyAvailable.CHECK_IN_DATE, request.getCheckInDate());
        more.put(Constant.KeyAvailable.SITE_ID, request.getSiteId());
        more.put("siteName", request.getSiteName());
        more.put(Constant.KeyAvailable.TICKET_LIST, new ArrayList<>(request.getTickets()));

        PartnerMapping mapping = partnerMappingRepository
                .findByPartnerEntityIdAndLocalEntityType(request.getSiteId().longValue(), Constant.KeyAvailable.TICKET_SITE);

        Optional.ofNullable(mapping).map(PartnerMapping::getLocalEntityId)
                .flatMap(ticketSiteRepository::findById)
                .ifPresent(ticketSite -> more.put("typeName", ticketSite.getTypeName()));

        item.setMoreInfo(more);

        item.setPrice(request.getTotalAmount());
        return item;
    }

    private Cart.Item createNewItemProduct(AddTicketCartForm request, LocalDate today, String langCode) {

        if (request.getOrders().isEmpty()) {
            throw new NVException(ErrorCode.CART_EMPTY_NOT_ALLOWED);
        }

        if (request.getOrders().size() > 1) {
            throw new NVException(ErrorCode.CAN_ONLY_ONE_ITEM_ALLOWED);
        }

        Cart.Item item = new Cart.Item();
        item.setItemId(new ObjectId().toHexString());
        item.setType(request.getType());
        item.setQuantity(1);

        Map<String, Object> more = new HashMap<>();
        CreateBookingForm.Order order = request.getOrders().getFirst();
        order.setThumbnail(order.getThumbnail().replace(applicationConfig.getCdnUrl(), ""));
        if (order.getCheckInDate() != null && order.getTicketBookingDeadline() != null) {
            LocalDate checkInDate = LocalDate.parse(order.getCheckInDate());
            LocalDate deadline = checkInDate.minusDays(order.getTicketBookingDeadline());
            Boolean isExpired = today.isAfter(deadline);
            if (Boolean.TRUE.equals(isExpired)) {
                String message = messageTemplateRepository.findByCodeAndLanguage(ErrorCode.CHECK_IN_DATE_EXPIRED.toString(), langCode)
                        .map(MessageTemplate::getMessage)
                        .orElse(ErrorCode.SYSTEM_BUSY.toString());
                message = message.formatted(order.getTicketBookingDeadline());
                throw new NVException(message, true);
            }
            item.setExpired(today.isAfter(deadline));
        }
        more.put(Constant.KeyAvailable.CHECK_IN_DATE, order.getCheckInDate());
        more.put(Constant.KeyAvailable.ORDERS, order);

        item.setMoreInfo(more);

        List<CreateBookingForm.Coupon> coupons = Optional.ofNullable(request.getCoupons()).orElse(List.of())
                .stream()
                .map(coupon -> modelMapper.map(coupon, CreateBookingForm.Coupon.class))
                .toList();
        item.setCoupons(coupons);

        item.setPrice(request.getTotalAmount());
        return item;
    }

    private void mergeTickets(Cart.Item item, AddTicketCartForm request) {
        List<?> rawList = (List<?>) item.getMoreInfo().get(Constant.KeyAvailable.TICKET_LIST);

        List<CreateBookingForm.Ticket> existedList =
                new ArrayList<>(rawList.stream()
                        .map(o -> objectMapper.convertValue(o, CreateBookingForm.Ticket.class))
                        .toList());

        for (CreateBookingForm.Ticket newTicket : request.getTickets()) {
            CreateBookingForm.Ticket matched = existedList.stream()
                    .filter(t -> Objects.equals(t.getServiceRateId(), newTicket.getServiceRateId()))
                    .findFirst()
                    .orElse(null);

            if (matched != null) {
                matched.setQuantity(matched.getQuantity() + newTicket.getQuantity());
            } else {
                existedList.add(newTicket);
            }
        }
        item.getMoreInfo().put(Constant.KeyAvailable.TICKET_LIST, existedList);
    }

    private BigDecimal calculateItemTotal(Cart.Item item) {
        List<?> rawList = (List<?>) item.getMoreInfo().get(Constant.KeyAvailable.TICKET_LIST);

        List<CreateBookingForm.Ticket> tickets =
                rawList.stream()
                        .map(o -> objectMapper.convertValue(o, CreateBookingForm.Ticket.class))
                        .toList();
        return tickets.stream()
                .map(t -> t.getPrice().multiply(BigDecimal.valueOf(t.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BookingTicketMailInfo buildEmailContent(BookingOrder bookingOrder, List<CreateBookingForm.Ticket> tickets) {
        BookingTicketMailInfo mailInfo = new BookingTicketMailInfo();
        CreateBookingForm.Customer customer = Optional.ofNullable(bookingOrder.getMoreInfo().get(Constant.KeyAvailable.CUSTOMER_KEY))
                .map(value -> objectMapper.convertValue(value, CreateBookingForm.Customer.class))
                .orElse(null);
        assert customer != null;
        mailInfo.setEmail(customer.getEmail());
        mailInfo.setOrderCode(bookingOrder.getOrderCode());
        LocalDate date = LocalDate.parse(bookingOrder.getMoreInfo().get(Constant.KeyAvailable.CHECK_IN_DATE).toString(),
                DateTimeFormatter.ofPattern(Constant.KeyAvailable.YYYY_MM_DD));
        String checkInDate = date.format(DateTimeFormatter.ofPattern(Constant.KeyAvailable.DD_MM_YYYY));
        mailInfo.setCheckInDate(checkInDate);

        String paymentDeadLine = bookingOrder.getCreatedAt().plusDays(1).format(formatter5);
        mailInfo.setPaymentDeadline(paymentDeadLine);

        String ticketDetail = tickets.stream()
                .map(t -> String.format("%s (x%d)", t.getTitle(), t.getQuantity()))
                .collect(Collectors.joining(" - "));
        mailInfo.setTicketDetail(ticketDetail);
        mailInfo.setServiceName(tickets.getFirst().getServiceGroupTitle());

        String formattedPrice = df.format(bookingOrder.getPaymentAmount()).replace(",", ".");

        mailInfo.setTotalPrice(formattedPrice);
        BookingOrderStatus status = BookingOrderStatus.valueOf(bookingOrder.getOrderStatus());
        mailInfo.setStatus(status.getVietnamese());
        return mailInfo;
    }

    @Override
    public BookingTicketMailInfo buildEmailProduct(BookingOrder bookingOrder, List<CreateBookingForm.Order> orderList, Boolean createFile) {
        BookingTicketMailInfo mailInfo = new BookingTicketMailInfo();
        CreateBookingForm.Customer customer = objectMapper.convertValue(bookingOrder.getMoreInfo().get(Constant.KeyAvailable.CUSTOMER_KEY), CreateBookingForm.Customer.class);
        List<CreateBookingForm.Coupon> coupons = objectMapper.convertValue(bookingOrder.getMoreInfo().get(Constant.KeyAvailable.COUPONS), new TypeReference<>() {});
        CreateBookingForm.CancelInfo cancelInfo = objectMapper.convertValue(bookingOrder.getMoreInfo().get("cancel_info"), CreateBookingForm.CancelInfo.class);
        mailInfo.setOrderCode(bookingOrder.getOrderCode());
        mailInfo.setEmail(customer.getEmail());
        mailInfo.setPhone(customer.getPhone());
        mailInfo.setFullName(customer.getFirstName() + " " + customer.getLastName());

        LocalDate date = LocalDate.parse(orderList.getFirst().getCheckInDate(),
                DateTimeFormatter.ofPattern(Constant.KeyAvailable.YYYY_MM_DD));
        String checkInDate = date.format(DateTimeFormatter.ofPattern(Constant.KeyAvailable.DD_MM_YYYY));
        mailInfo.setCheckInDate(checkInDate);

        String formattedPrice = df.format(bookingOrder.getPaymentAmount()).replace(",", ".");

        mailInfo.setTotalPrice(formattedPrice);
        PaymentLog paymentLog = paymentLogRepository.findByOrders(bookingOrder.getOrderCode());
        PaymentStatus status = PaymentStatus.fromValue(paymentLog.getStatus());
        mailInfo.setStatus(BookingOrderStatus.fromValue(bookingOrder.getOrderStatus()).getVietnamese());
        mailInfo.setPaymentStatus(status.getValue());

        String createdAtStr = bookingOrder.getCreatedAt().format(formatter);
        mailInfo.setCreatedAt(createdAtStr);

        String paymentDeadLine = bookingOrder.getCreatedAt().plusMinutes(30).format(formatter2);
        mailInfo.setPaymentDeadline(paymentDeadLine);
        mailInfo.setPaymentTime(paymentLog.getPaymentDate() != null ? paymentLog.getPaymentDate().format(formatter) : "");
        mailInfo.setBookingOrder(bookingOrder.getBookingOrder());
        mailInfo.setServiceStatus(bookingOrder.getServiceStatus());

        List<BookingTicketMailInfo.ItemOrder> itemOrders = new ArrayList<>();
        orderList.forEach(order -> {
            BookingTicketMailInfo.ItemOrder itemOrder = new BookingTicketMailInfo.ItemOrder();

            itemOrder.setProductId(order.getProductId());
            itemOrder.setProductName(order.getProductName());
            itemOrder.setProductThumbnail(applicationConfig.getCdnUrl() + order.getThumbnail());
            itemOrder.setProductTypeCode(order.getProductType().getCode());
            itemOrder.setProductTypeName(order.getProductType().getName());
            itemOrder.setProductPackageName(order.getPackageName());

            List<String> surcharges = order.getSurcharges().stream().map(PackageSurchargeView.SurchargeChildView::getName).toList();
            itemOrder.setSurcharges(surcharges);

            List<BookingTicketMailInfo.QuantilyObject> objects = order.getTickets().stream().map(ticket -> {
                BookingTicketMailInfo.QuantilyObject quantilyObject = new BookingTicketMailInfo.QuantilyObject();
                quantilyObject.setObjectName(ticket.getClassify());
                quantilyObject.setQuantity(String.valueOf(ticket.getQuantity()));
                return quantilyObject;
            }).toList();
            itemOrder.setObjects(objects);
            itemOrders.add(itemOrder);
        });
        if (ObjectUtils.isNotEmpty(coupons)) {
            mailInfo.setDiscountAmount(bookingOrder.getTotalPrice().subtract(bookingOrder.getPaymentAmount()).toPlainString());
            mailInfo.setSavingAmount(bookingOrder.getTotalPrice().subtract(bookingOrder.getPaymentAmount()).toPlainString());
        }

        if (cancelInfo != null) {
            LocalDateTime dateRequestTime = LocalDateTime.parse(String.valueOf(cancelInfo.getRequestDate()));
            String requestTime = dateRequestTime.format(DateTimeFormatter.ofPattern(Constant.KeyAvailable.DD_MM_YYYY));
            mailInfo.setRequestTime(requestTime);
            mailInfo.setReason(cancelInfo.getReason());
            if ("CUSTOMER".equals(cancelInfo.getType())) {
                List<UserInfo> usersInfoViews = userProxy.getUserId(List.of(cancelInfo.getIdUserRequest()));
                mailInfo.setRequester(usersInfoViews.getFirst().getFullname());
            } else {
                mailInfo.setRequester("Sentrip");
            }
        }
        mailInfo.setItems(itemOrders);
        mailInfo.setMailReceiver(customer.getEmail());
        mailInfo.setAdvertises(new ArrayList<>());
        List<String> advertises = checkAttachedFiles(bookingOrder, mailInfo, orderList, createFile);
        mailInfo.setAttachedFiles(advertises);
        return mailInfo;
    }



    private List<String> checkAttachedFiles(BookingOrder bookingOrder, BookingTicketMailInfo mailInfo, List<CreateBookingForm.Order> orderList, Boolean createFile) {
        List<String> advertises = new ArrayList<>();
        if (Boolean.TRUE.equals(createFile)) {
            List<ProductGroupPackageSchedule> groupPackageSchedules = null;
            Set<Long> packageIds = orderList.stream().map(CreateBookingForm.Order::getPackageId).collect(Collectors.toSet());
            if (!List.of(Constant.ProductType.TICKET, Constant.ProductType.SPA).contains(orderList.getFirst().getProductType().getCode())) {
                groupPackageSchedules = productGroupPackageScheduleRepository.findProductGroupPackageScheduleByIdIn(new ArrayList<>(packageIds));
            }
            Boolean requestInvoice = objectMapper.convertValue(bookingOrder.getMoreInfo().get("requestInvoice"), Boolean.class);
            CreateBookingForm.Invoice invoice = objectMapper.convertValue(bookingOrder.getMoreInfo().get("invoice"), CreateBookingForm.Invoice.class);
            createPdfBookingOrder(bookingOrder, orderList, mailInfo, advertises, groupPackageSchedules, Boolean.TRUE.equals(requestInvoice) ? invoice : null);
        } else {
            if (bookingOrder.getOrderStatus().equals(BookingOrderStatus.CONFIRM.getValue()) && Objects.equals(bookingOrder.getPaymentStatus(), PaymentStatus.SUCCESS.getValue()) && bookingOrder.getFiles().isEmpty()) {
                advertises.addAll(bookingOrder.getAttachFileUrls().stream()
                        .map(url -> applicationConfig.getCdnUrl() + url)
                        .toList());
            } else if (bookingOrder.getOrderStatus().equals(BookingOrderStatus.WAIT_EXPORT_INVOICED.getValue()) && Objects.equals(bookingOrder.getPaymentStatus(), PaymentStatus.SUCCESS.getValue()) && !bookingOrder.getFiles().isEmpty()) {
                advertises.addAll(bookingOrder.getFiles().stream().map(f -> applicationConfig.getCdnUrl() + "/service/" + f.getUrl()).toList());
            }
        }
        return advertises;
    }

    @Override
    public void createPdfBookingOrder(BookingOrder bookingOrder, List<CreateBookingForm.Order> orderList, BookingTicketMailInfo mailInfo, List<String> attachFileUrls, List<ProductGroupPackageSchedule> groupPackageSchedules, CreateBookingForm.Invoice invoice) {
        try {
            // Cài đặt Font và Màu sắc
            BaseFont baseFontBold = BaseFont.createFont("/static/Inter-Bold.otf", BaseFont.IDENTITY_H, BaseFont.EMBEDDED, true);
            BaseFont baseFont = BaseFont.createFont("/static/Inter-Medium.otf", BaseFont.IDENTITY_H, BaseFont.EMBEDDED, true);

            Font fontNormal10 = new Font(baseFont, 10, Font.NORMAL);
            Font fontNormal12 = new Font(baseFont, 12, Font.NORMAL);
            Font fontBold = new Font(baseFontBold, 10, Font.NORMAL);
            Font fontBold12 = new Font(baseFontBold, 12, Font.NORMAL);

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            Document document = new Document(PageSize.A4, 24, 24, 0, 24);

            PdfWriter writer = PdfWriter.getInstance(document, out);
            BaseColor blueSentrip = new BaseColor(43, 71, 153);
            writer.setPageEvent(new HeaderEvent(blueSentrip));
            document.open(); // Document is opened here

            // PHẦN NỀN XANH & LOGO ---
            PdfPTable logoTable = new PdfPTable(1);
            logoTable.setTotalWidth(PageSize.A4.getWidth());
            logoTable.setLockedWidth(true);

            PdfPCell logoCell = new PdfPCell();
            logoCell.setBorder(Rectangle.NO_BORDER);
            logoCell.setBackgroundColor(blueSentrip);
            logoCell.setPaddingLeft(19f);
            logoCell.setPaddingBottom(9f);
            logoCell.setPaddingTop(9f);

            logoTable.addCell(logoCell);
            logoTable.writeSelectedRows(0, -1, 0, PageSize.A4.getHeight(), writer.getDirectContent());

            InputStream logoStream = getClass().getResourceAsStream("/static/Logo.png");
            if (logoStream != null) {
                Image logoImg = Image.getInstance(logoStream.readAllBytes());
                logoImg.setInterpolation(true);
                logoImg.scaleToFit(80, 42); // Chỉnh kích thước logo
                logoCell.addElement(logoImg);
            }

            logoTable.addCell(logoCell);
            logoTable.setSpacingAfter(12f);
            document.add(logoTable);

            // --- 3. TIÊU ĐỀ & MÃ ĐƠN HÀNG (Dưới thanh xanh) ---
            PdfPTable titleTable = new PdfPTable(2);
            titleTable.setWidthPercentage(100);
            titleTable.setWidths(new float[]{60, 40});

            PdfPCell cellTitle = new PdfPCell(new Phrase(orderList.getFirst().getProductName(), new Font(baseFont, 16, Font.NORMAL)));
            cellTitle.setBorder(Rectangle.NO_BORDER);
            cellTitle.setVerticalAlignment(Element.ALIGN_BOTTOM);
            titleTable.addCell(cellTitle);

            // Mã đơn hàng với số màu xanh
            Phrase codePhrase = new Phrase();
            codePhrase.add(new Chunk("Mã đơn hàng: ", fontNormal10));
            codePhrase.add(new Chunk(bookingOrder.getOrderCode(), new Font(baseFont, 12, Font.NORMAL, blueSentrip)));

            PdfPCell cellCode = new PdfPCell(codePhrase);
            cellCode.setHorizontalAlignment(Element.ALIGN_RIGHT);
            cellCode.setVerticalAlignment(Element.ALIGN_BOTTOM);
            cellCode.setBorder(Rectangle.NO_BORDER);
            titleTable.addCell(cellCode);

            document.add(titleTable);

            LineSeparator ls = new LineSeparator(0.5f, 100, BaseColor.LIGHT_GRAY, Element.ALIGN_CENTER, 5);
            Paragraph lineParagraph = new Paragraph();
            lineParagraph.add(new Chunk(ls));
            lineParagraph.setSpacingAfter(2f);
            document.add(lineParagraph);

            for (CreateBookingForm.Order order : orderList) {
                // --- GÓI DỊCH VỤ ---
                document.add(new Paragraph(" " + order.getPackageName(), fontBold12));
                if (ObjectUtils.isNotEmpty(order.getSurcharges())) {
                    Paragraph paragraph = new Paragraph("   • Dịch vụ đi kèm : " + String.join(", ", order.getSurcharges()
                            .stream()
                            .map(PackageSurchargeView.SurchargeChildView::getName)
                            .toList()), fontNormal10);
                    paragraph.setSpacingAfter(4f);
                    document.add(paragraph);
                }
            }

            document.add(lineParagraph);

            // --- THÔNG TIN NGƯỜI ĐẠI DIỆN (Dùng Table 4 cột) ---
            String[] headers = {"Ngày sử dụng", "Khách hàng", "Số điện thoại", "Email"};
            String[] values = {mailInfo.getCheckInDate(), mailInfo.getFullName(), "+" + mailInfo.getPhone(), mailInfo.getEmail()};
            generalInformationBlock(document, fontBold12, fontNormal10, "Thông tin người đại diện", headers, values);
            document.add(lineParagraph);

            // --- THÔNG TIN XUẤT HÓA ĐƠN GTGT
            if (invoice != null
                    && !StringUtils.isBlank(invoice.getCompanyName())
                    && !StringUtils.isBlank(invoice.getTaxCode())
                    && !StringUtils.isBlank(invoice.getEmail())
                    && !StringUtils.isBlank(invoice.getAddress())) {
                headers = new String[]{"Tên công ty", "Mã số thuế", "Email", "Địa chỉ"};
                values = new String[]{invoice.getCompanyName(), invoice.getTaxCode(), invoice.getEmail(), invoice.getAddress()};
                generalInformationBlock(document, fontBold12, fontNormal10, "Thông tin xuất hóa đơn GTGT", headers, values);
                document.add(lineParagraph);
            }

            // --- THÔNG TIN VÉ ---
            Font fontBlueBold = new Font(baseFont, 12, Font.NORMAL, blueSentrip);
            Phrase ticketInfo = new Phrase();
            ticketInfo.add(new Chunk("Thông tin vé ", fontBold12));
            int quantityTicket = orderList.stream().flatMap(o -> o.getTickets().stream()).mapToInt(t -> t.getQuantity() != null ? t.getQuantity() : 0).sum();
            ticketInfo.add(new Chunk("(" + quantityTicket + " vé)", fontBlueBold));
            Paragraph pTitle = new Paragraph(ticketInfo);
            pTitle.setSpacingAfter(8f);
            document.add(pTitle);

            Map<Key, List<CreateBookingForm.Ticket>> map = orderList.stream()
                    .filter(order -> order != null && order.getTickets() != null)
                    .flatMap(order -> order.getTickets().stream())
                    .filter(ticket -> ticket != null
                            && ticket.getIdClassify() != null
                            && ticket.getClassify() != null)
                    .collect(Collectors.groupingBy(this::buildKey));
            for (Map.Entry<Key, List<CreateBookingForm.Ticket>> entry : map.entrySet()) {
                Key key = entry.getKey();
                List<CreateBookingForm.Ticket> tickets = entry.getValue();
                int quantity = tickets.stream().mapToInt(t -> t.getQuantity() != null ? t.getQuantity() : 0).sum();

                Phrase ticketInfo2 = new Phrase();
                ticketInfo2.add(new Chunk("  • " + key.classify() + " x ", fontNormal12));
                ticketInfo2.add(new Chunk(quantity < 10 ? "0" + quantity : String.valueOf(quantity), fontBold));
                Paragraph test = new Paragraph(ticketInfo2);
                test.setSpacingAfter(2f);
                document.add(test);
            }

            // --- THÔNG TIN LỊCH TRÌNH
            // Nếu là loại tour, du thuyền thì mới có khối này
            if (ObjectUtils.isNotEmpty(groupPackageSchedules)) {
                PdfPTable block = new PdfPTable(1);
                block.setWidthPercentage(100);
                block.setSpacingBefore(15);

                PdfPCell outerCell = new PdfPCell();
                outerCell.setBorder(Rectangle.NO_BORDER);
                outerCell.setPaddingLeft(15);
                outerCell.setPaddingBottom(20);
                outerCell.setCellEvent(new RoundedBorder());

                Paragraph titleSchedule = new Paragraph("Thông tin lịch trình", fontBold12);
                titleSchedule.setSpacingAfter(5);
                outerCell.addElement(titleSchedule);

                for (ProductGroupPackageSchedule productGroupPackageSchedule : groupPackageSchedules) {
                    Paragraph pDay = new Paragraph("Lịch trình (" + productGroupPackageSchedule.getProductPackage().getName() + "): " + productGroupPackageSchedule.getName(), fontNormal12);
                    pDay.setSpacingAfter(5);
                    outerCell.addElement(pDay);

                    PdfPTable timelineTable = new PdfPTable(2);
                    timelineTable.setWidths(new float[]{1, 30});
                    timelineTable.setWidthPercentage(100);

                    for (int i = 0; i < productGroupPackageSchedule.getInfoSchedules().size(); i++) {
                        ProductPackageInfoSchedule item = productGroupPackageSchedule.getInfoSchedules().get(i);
                        boolean isFirst = (i == 0);
                        boolean isLast = (i == productGroupPackageSchedule.getInfoSchedules().size() - 1);

                        PdfPCell iconCell = new PdfPCell();
                        iconCell.setBorder(Rectangle.NO_BORDER);
                        iconCell.setMinimumHeight(40);
                        iconCell.setCellEvent(new Timeline(isFirst, isLast, blueSentrip));
                        timelineTable.addCell(iconCell);

                        PdfPCell contentCell = new PdfPCell();
                        contentCell.setBorder(Rectangle.NO_BORDER);
                        contentCell.setPaddingTop(0f);
                        contentCell.setPaddingBottom(15);

                        Paragraph pTime = new Paragraph(item.getHours().format(DateTimeFormatter.ofPattern("HH:mm")), fontNormal10);
                        Paragraph pDesc = new Paragraph(item.getDescription(), fontNormal10);
                        pDesc.setSpacingBefore(10f);

                        contentCell.addElement(pTime);
                        contentCell.addElement(pDesc);
                        timelineTable.addCell(contentCell);
                    }
                    outerCell.addElement(timelineTable);
                }

                block.addCell(outerCell);
                document.add(block);
            }

            LineSeparator ls1 = new LineSeparator(0.5f, 100, BaseColor.WHITE, Element.ALIGN_CENTER, 5);
            Paragraph lineParagraph1 = new Paragraph();
            lineParagraph1.add(new Chunk(ls1));
            lineParagraph1.setSpacingAfter(2f);
            document.add(lineParagraph1);

            Product product = productRepository.getDetail(orderList.getFirst().getProductId());
            if (product != null && product.getStatus() == 2) {
                // --- CÁC ĐIỀU KHOẢN (Vòng lặp để tạo các mục giống nhau) ---
                for (ProductPolicies section : product.getProductPolicies()) {
                    PdfPTable block = new PdfPTable(1);
                    block.setWidthPercentage(100);
                    block.setKeepTogether(true);

                    PdfPCell titleCell = new PdfPCell(new Phrase(section.getProductTypePolicy().getName(), fontBold12));
                    titleCell.setBorder(Rectangle.NO_BORDER);
                    titleCell.setPaddingTop(9f);
                    titleCell.setPaddingBottom(4f);
                    block.addCell(titleCell);

                    String html = section.getValue()
                            .replaceAll("(?i)<br\\s*?/?>", "\n")
                            .replaceAll("(?i)</p>", "\n");
                    String plainText = Jsoup.parse(html).text();
                    PdfPCell contentCell = new PdfPCell(
                            new Phrase(plainText, fontNormal10)
                    );
                    contentCell.setBorder(Rectangle.NO_BORDER);
                    contentCell.setPaddingBottom(9f);
                    contentCell.setHorizontalAlignment(Element.ALIGN_JUSTIFIED);
                    block.addCell(contentCell);
                    document.add(block);
                }
            }
            document.close();
            writer.close();

            String fileName = "SenTrip_Thông tin đơn hàng_" + bookingOrder.getOrderCode() + ".pdf";
            String encodedFilename = URLEncoder.encode(fileName, StandardCharsets.UTF_8)
                    .replace("+", "%20");
            String file = fileProxy.uploadFileStreamingBlocking(out.toByteArray(), encodedFilename)
                    .stream().map(u -> applicationConfig.getCdnUrl() + "/" + u).toList().getFirst();
            attachFileUrls.add(file);

        } catch (Exception e) {
            log.info(e.getMessage());
        }
        if (!attachFileUrls.isEmpty()) {
            bookingOrder.setAttachFileUrls(
                    attachFileUrls.stream()
                            .map(url -> url.replace(applicationConfig.getCdnUrl(), ""))
                            .toList()
            );
            attachFileUrls.clear();
            bookingOrderRepository.save(bookingOrder);
        }
    }

    private void generalInformationBlock(Document document, Font fontSemiBold, Font fontMedium, String title, String[] headers, String[] values) throws DocumentException {
        document.add(new Paragraph(title, fontSemiBold));
        PdfPTable infoTable = new PdfPTable(4);
        infoTable.setWidthPercentage(100);
        infoTable.setSpacingBefore(5);

        float[] columnWidths = {2.5f, 2f, 2.5f, 3f};
        infoTable.setWidths(columnWidths);

        for (String h : headers) {
            PdfPCell hCell = new PdfPCell(new Phrase(h, fontMedium));
            hCell.setBorder(Rectangle.NO_BORDER);
            hCell.setPaddingBottom(5);
            infoTable.addCell(hCell);
        }
        for (String value : values) {
            PdfPCell vCell;
            vCell = new PdfPCell(new Phrase(value, fontMedium));
            vCell.setBorder(Rectangle.NO_BORDER);
            vCell.setPaddingTop(5);
            infoTable.addCell(vCell);
        }
        document.add(infoTable);
    }

    private void validateTicketLimit(Cart.Item item) {
        List<?> rawTicketList = (List<?>) item.getMoreInfo().get(Constant.KeyAvailable.TICKET_LIST);
        List<CreateBookingForm.Ticket> listTickets =
                new ArrayList<>(rawTicketList.stream()
                        .map(o -> objectMapper.convertValue(o, CreateBookingForm.Ticket.class))
                        .toList());

        int total = listTickets.stream()
                .map(t -> t.getQuantity() == null ? 0 : t.getQuantity())
                .reduce(0, Integer::sum);

        if (total > 200) {
            throw new NVException(ErrorCode.CART_ITEM_TICKET_LIMIT_EXCEEDED);
        }
    }

    private BookingTicketSuccessMailInfo buildEmailSuccessContent(BookingOrder bookingOrder, String hashCode) {
        BookingTicketSuccessMailInfo successMailInfo = new BookingTicketSuccessMailInfo();

        CreateBookingForm.Customer customer = Optional.ofNullable(bookingOrder.getMoreInfo().get(Constant.KeyAvailable.CUSTOMER_KEY))
                .map(value -> objectMapper.convertValue(value, CreateBookingForm.Customer.class))
                .orElse(null);
        assert customer != null;
        successMailInfo.setOrderCode(bookingOrder.getOrderCode());
        successMailInfo.setEmail(customer.getEmail());
        successMailInfo.setCustomerName(customer.getName());
        successMailInfo.setTransactionNo(bookingOrder.getPaymentTransactionNo());

        String formattedPrice = df.format(bookingOrder.getPaymentAmount()).replace(",", ".");
        successMailInfo.setPaymentAmount(formattedPrice);

        String paymentDate = bookingOrder.getPaymentDate().format(formatter5);
        successMailInfo.setPaymentDate(paymentDate);
        successMailInfo.setPaymentMethod(bookingOrder.getPaymentMethod());

        Map<String, Object> bookingInfo = bookingOrder.getMoreInfo();

        List<?> rawItems = (List<?>) bookingInfo.get(Constant.KeyAvailable.TICKET_LIST);
        List<CreateBookingForm.Ticket> tickets =
                new ArrayList<>(rawItems.stream()
                        .map(o -> objectMapper.convertValue(o, CreateBookingForm.Ticket.class))
                        .toList());

        successMailInfo.setServiceName(tickets.getFirst().getServiceGroupTitle());
        successMailInfo.setBookingCode(bookingOrder.getPartnerOrderCode());

        String ticketDetail = tickets.stream()
                .map(t -> String.format("%s (x%d)", t.getTitle(), t.getQuantity()))
                .collect(Collectors.joining(" - "));
        successMailInfo.setTicketDetail(ticketDetail);

        LocalDate date = LocalDate.parse(bookingOrder.getMoreInfo().get(Constant.KeyAvailable.CHECK_IN_DATE).toString(),
                DateTimeFormatter.ofPattern(Constant.KeyAvailable.YYYY_MM_DD));
        String checkInDate = date.format(DateTimeFormatter.ofPattern(Constant.KeyAvailable.DD_MM_YYYY));
        successMailInfo.setCheckInDate(checkInDate);

        successMailInfo.setSiteAddress(bookingInfo.get("address").toString());
        PartnerMapping mapping = partnerMappingRepository
                .findByPartnerEntityIdAndLocalEntityType(((Number) bookingInfo.get(Constant.KeyAvailable.SITE_ID)).longValue(), Constant.KeyAvailable.TICKET_SITE);

        Optional.ofNullable(mapping).map(PartnerMapping::getLocalEntityId)
                .flatMap(ticketSiteRepository::findById)
                .ifPresent(ticketSite -> successMailInfo.setSiteTime(ticketSite.getOpeningTime() + " - " + ticketSite.getClosingTime()));

        successMailInfo.setHtmlTicket(createViewTicketInMail(successMailInfo.getBookingCode(), hashCode));

        return successMailInfo;
    }

    private String createViewTicketInMail(String bookingCode, String hashCode) {
        List<TicketView> listTicket = ezCloudProxy.viewTicket(bookingCode, hashCode, null);
        if (!CollectionUtils.isEmpty(listTicket)) {
            StringBuilder html = new StringBuilder();
            html.append("<table width=\"100%\" border=\"0\" cellspacing=\"0\" cellpadding=\"0\">");

            List<String> qrSave = new ArrayList<>();

            for (int i = 0; i < listTicket.size(); i += 2) {
                String content = listTicket.get(i).getContent();
                String imgUrl = fileService.convertBase64ToPng(extractBase64FromImg(content));
                if (StringUtils.isNotBlank(imgUrl)) {
                    content = replaceImgTag(content, imgUrl);
                    qrSave.add(imgUrl);
                }

                html.append("<tr>");
                html.append("<td width=\"50%\" style=\"vertical-align: top; padding:0 0 12px; text-align:center;\">")
                        .append(content)
                        .append("</td>");

                if (i + 1 < listTicket.size()) {
                    content = listTicket.get(i + 1).getContent();
                    imgUrl = fileService.convertBase64ToPng(extractBase64FromImg(content));
                    if (StringUtils.isNotBlank(imgUrl)) {
                        content = replaceImgTag(content, imgUrl);
                        qrSave.add(imgUrl);
                    }
                    html.append("<td width=\"50%\" style=\"vertical-align: top; padding:0 0 12px; text-align:center;\">")
                            .append(content)
                            .append("</td>");
                } else {
                    html.append("<td width=\"50%\"></td>");
                }

                html.append("</tr>");
            }

            html.append("</table>");
            fileTransferProducer.sendToQueue(qrSave);

            return html.toString();
        }
        return "";
    }

    String replaceImgTag(String imgTag, String newUrl) {
        newUrl = applicationConfig.getCdnUrl() + "/" + newUrl;
        return imgTag.replaceAll(
                "src=\"data:image/png;base64,[^\"]+\"",
                "src=\"" + newUrl + "\""
        );
    }

    @SuppressWarnings("java:S5850")
    private String extractBase64FromImg(String html) {
        html = html.replace("\\\"", "\"")
                .replace("\\n", "")
                .replace("\\t", "")
                .replaceAll("^\"|\"$", "");
        Pattern pattern = Pattern.compile("src=\"data:image/[^;]+;base64,([^\"]+)\"");
        Matcher matcher = pattern.matcher(html);
        if (matcher.find()) {
            return matcher.group(1);
        }
        return null;
    }

    @Override
    public String regeneratePaymentCode(CreateBookingForm form, String orderCode) {
        JwtUser user = jwtUserService.getUser();
        return paymentService.createPaymentInfo(form, orderCode, user.getId(), user.getUsername(), true);
    }

    @Override
    public String reCreate(String orderCode) {
        BookingOrder bookingOrder = bookingOrderRepository.findByOrderCode(orderCode);
        if (bookingOrder == null) {
            throw new NVException(ErrorCode.ORDER_PRODUCT_FOUND);
        }
        try {
            List<CreateBookingForm.Order> orders = objectMapper.convertValue(bookingOrder.getMoreInfo().get(Constant.KeyAvailable.ORDERS), new TypeReference<>() {});
            ProductTypeView typeView = orders.getFirst().getProductType();
            Long productId = orders.getFirst().getProductId();
            Boolean checkProductIsActiveAndProgramRunning = productRepository.existsProductActiveWithProgramRunningById(productId);
            if (Boolean.FALSE.equals(checkProductIsActiveAndProgramRunning)) {
                throw new NVException(ErrorCode.PRODUCT_NOT_ACTIVE_SALE);
            }
            return StringUtilCustom.createLinkDetailProduct(applicationConfig, typeView.getCode(), productId);
        } catch (Exception e) {
            log.error(e.getMessage());
            throw new NVException(ErrorCode.SYSTEM_ERROR);
        }
    }

    private Key buildKey(CreateBookingForm.Ticket item) {
        Long idClassify = item.getIdClassify();
        String classify = item.getClassify();
        return new Key(idClassify, classify);
    }

    private KeyObjectPrice buildKeyObjectPrice(Long productId, Long productPackageId, String checkInDate) {
        return new KeyObjectPrice(productId, productPackageId, checkInDate);
    }

    record Key(Long idClassify, String classify) {

        @Override
            public boolean equals(Object o) {
                if (this == o) return true;
                if (!(o instanceof Key(Long idClassify1, String classify1))) return false;
                return Objects.equals(idClassify, idClassify1)
                        && Objects.equals(classify, classify1);
            }

    }

    record KeyObjectPrice(Long productId, Long productPackageId, String checkInDate) {

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof KeyObjectPrice(Long productId1, Long productPackageId1, String checkInDate1))) return false;
            return Objects.equals(productId, productId1)
                    && Objects.equals(productPackageId, productPackageId1)
                    && Objects.equals(checkInDate, checkInDate1);
        }

    }
}
