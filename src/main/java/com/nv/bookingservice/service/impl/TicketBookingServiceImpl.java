package com.nv.bookingservice.service.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nv.bookingservice.api.forms.*;
import com.nv.bookingservice.api.forms.ticket.*;
import com.nv.bookingservice.api.view.*;
import com.nv.bookingservice.api.view.ticket.CreateBookingView;
import com.nv.bookingservice.api.view.ticket.TicketBookingDetailView;
import com.nv.bookingservice.api.view.ticket.TicketView;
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
import com.nv.bookingservice.infrastructure.proxy.PaymentProxy;
import com.nv.bookingservice.infrastructure.rabbitmq.producer.SendFileTransferProducer;
import com.nv.bookingservice.model.PartnerMapping;
import com.nv.bookingservice.model.TicketSite;
import com.nv.bookingservice.model.document.BookingOrder;
import com.nv.bookingservice.model.document.Cart;
import com.nv.bookingservice.model.document.PaymentLog;
import com.nv.bookingservice.model.product.Product;
import com.nv.bookingservice.repositories.CartRepository;
import com.nv.bookingservice.repositories.PartnerMappingRepository;
import com.nv.bookingservice.repositories.PaymentLogRepository;
import com.nv.bookingservice.repositories.TicketSiteRepository;
import com.nv.bookingservice.repositories.nosql.BookingOrderRepository;
import com.nv.bookingservice.repositories.product.ProductRepository;
import com.nv.bookingservice.service.*;
import com.nv.bookingservice.service.ezcloud.TicketItemValidatorService;
import com.nv.bookingservice.utils.PriceUtils;
import com.nv.bookingservice.utils.StringUtilCustom;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.bson.types.ObjectId;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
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
    private final SendFileTransferProducer fileTransferProducer;

    private final ObjectMapper objectMapper = new ObjectMapper();

    private static final String CUSTOMER_KEY = "customer";

    private static final String TICKET = "TICKET";
    private static final String TICKET_LIST = "tickets";
    private static final String ORDERS = "orders";
    private static final String SITE_ID = "siteId";
    private static final String CHECK_IN_DATE = "checkInDate";
    private static final String TICKET_SITE = "TICKET_SITE";
    private final ModelMapper modelMapper;
    private final ProductRepository productRepository;

    @Value("${ezcloud.markup.price.percent}")
    private String ezMarkupPricePercent;

    @Value("${cdn.url}")
    private String cdnUrl;

    @Override
    public List<PaymentGatewayView> getPaymentMethods(String langCode) {
        String token = jwtUserService.getTokenFromRequest();
        return paymentProxy.getPaymentGateway(token, langCode);
    }

    @Override
    @Transactional
    public CreateBookingView createBooking(CreateBookingForm form, Boolean isFromCart, HttpServletRequest servletRequest) {
        CreateBookingView createBookingView = new CreateBookingView();
        JwtUser user = jwtUserService.getUser();
        String orderCode = generateOrderCode();
        if (!form.getType().equals(Constant.ProductType.TICKET)) {
            return createBookProduct(form, isFromCart, orderCode, servletRequest);
        }
        ticketItemValidatorService.validateTicketRequest(form.getSiteId(),
                form.getCheckInDate(), form.getTickets(), form.getTotalAmount(), form.getPaymentAmount());

        CreateBookingRequest request = mapper.map(form, CreateBookingRequest.class);
        request.setPaymentMethod("TRANSFER");
        request.setPaymentGatewayCode(null);

        BookingOrder bookingOrder = createBookingOrder(user.getId(), orderCode, "EZCLOUD", form);

        Map<String, Object> moreInfo = createInfoTicket(form, bookingOrder);

        bookingOrder.setMoreInfo(moreInfo);

        //Markup Price
        float markUpPrice = Float.parseFloat(ezMarkupPricePercent);
        if (markUpPrice > 0) {
            double totalAmount = request.getTotalAmount();
            double paymentAmount = request.getPaymentAmount();
            totalAmount = PriceUtils.removeMakeupPrice(totalAmount, ezMarkupPricePercent);
            paymentAmount = PriceUtils.removeMakeupPrice(paymentAmount, ezMarkupPricePercent);
            request.setTotalAmount(totalAmount);
            request.setPaymentAmount(paymentAmount);

            List<CreateBookingForm.Ticket> ticketList = new ArrayList<>();
            request.getTickets().forEach(ticket -> {
                double price = ticket.getPrice();
                price = PriceUtils.removeMakeupPrice(price, ezMarkupPricePercent);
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
            createBookingView.setPaymentData(createPaymentInfo(form, orderCode, user.getId(),
                    user.getUsername()));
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
    }

    private CreateBookingView createBookProduct(CreateBookingForm form, Boolean isFromCart, String orderCode, HttpServletRequest request) {
        if (Boolean.FALSE.equals(form.getIsConfirm())) {
            throw new NVException(ErrorCode.IS_CONFIRM_REQUIRED);
        }
        String langCode = request.getHeader("langCode");
        CreateBookingView createBookingView = new CreateBookingView();
        JwtUser user = jwtUserService.getUser();

        BookingOrder bookingOrder = createBookingOrder(user.getId(), orderCode, "NAMVIET", form);

        bookingOrderRepository.save(bookingOrder);

        //gửi mail tới user
//        mailService.sendMailOrderTicketCreated(buildEmailContent(bookingOrder, form.getTickets()));

        if (Boolean.FALSE.equals(isFromCart)) {
//            createBookingView.setPaymentData(createPaymentInfo(form, orderCode, user.getId(),
//                    user.getUsername()));
            createBookingView.setPaymentData("#ABCXYZ1234");
        }
        createBookingView.setOrderCode(orderCode);
        return createBookingView;
    }

    private Map<String, Object> createInfoTicket(CreateBookingForm request, BookingOrder bookingOrder) {
        Map<String, Object> moreInfo = new HashMap<>();
        moreInfo.put(SITE_ID, request.getSiteId());
        moreInfo.put("currency", request.getCurrency());
        moreInfo.put("bookingName", request.getBookingName());
        moreInfo.put("note", request.getNote());
        moreInfo.put(CUSTOMER_KEY, request.getCustomer());
        moreInfo.put(TICKET_LIST, request.getTickets());
        moreInfo.put("issuedTicket", Boolean.FALSE);
        moreInfo.put("requestInvoice", request.getRequestInvoice());

        int totalTicketQuantity = request.getTickets().stream()
                .mapToInt(t -> t.getQuantity() != null ? t.getQuantity() : 0)
                .sum();
        moreInfo.put("ticketQuantity", totalTicketQuantity);

        if (Boolean.TRUE.equals(request.getRequestInvoice())) {
            moreInfo.put("invoice", request.getInvoice());
        }
        moreInfo.put("coupons", request.getCoupons());

        PartnerMapping mapping = partnerMappingRepository
                .findByPartnerEntityIdAndLocalEntityType(request.getSiteId().longValue(), TICKET_SITE);

        Long localEntityId = Optional.ofNullable(mapping)
                .map(PartnerMapping::getLocalEntityId)
                .orElse(null);

        if (localEntityId != null) {
            TicketSite ticketSite = ticketSiteRepository.findById(localEntityId).orElse(null);
            if (ticketSite != null) {
                bookingOrder.setOrderName("Vé khu vui chơi " + ticketSite.getName());
                moreInfo.put("siteName", ticketSite.getName());
                moreInfo.put(CHECK_IN_DATE, request.getCheckInDate());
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

    private Map<String, Object> createInfoTicketProduct(CreateBookingForm request) {
        Map<String, Object> moreInfo = new HashMap<>();
        moreInfo.put(CUSTOMER_KEY, request.getCustomer());
        moreInfo.put(ORDERS, request.getOrders());
        moreInfo.put("issuedTicket", Boolean.FALSE);
        moreInfo.put("requestInvoice", request.getRequestInvoice());

        int totalTicketQuantity = request.getOrders().stream().flatMap(order -> order.getTickets().stream())
                .mapToInt(t -> t.getQuantity() != null ? t.getQuantity() : 0)
                .sum();
        moreInfo.put("ticketQuantity", totalTicketQuantity);

        if (Boolean.TRUE.equals(request.getRequestInvoice())) {
            moreInfo.put("invoice", request.getInvoice());
        }
        moreInfo.put("coupons", request.getCoupons());

        Product product = productRepository.findById(request.getOrders().getFirst().getProductId()).orElse(null);
        if (product != null) {
            product.setBookingCount(product.getBookingCount() != null ? product.getBookingCount() + 1 : 1);
            productRepository.save(product);
        }

        return moreInfo;
    }

    private BookingOrder createBookingOrder(Long userId, String orderCode, String partnerCode, CreateBookingForm form) {
        BookingOrder bookingOrder = new BookingOrder();
        bookingOrder.setUserId(userId);
        bookingOrder.setOrderCode(orderCode);
        bookingOrder.setPartnerCode(partnerCode);
        bookingOrder.setOrderStatus(BookingOrderStatus.AWAIT_PAYMENT.getValue());
        bookingOrder.setOrderType(form.getType());
        bookingOrder.setTotalPrice(form.getTotalAmount());
        bookingOrder.setChannel(form.getChannel());
        bookingOrder.setPaymentAmount(form.getPaymentAmount());
        bookingOrder.setPaymentMethod(form.getPaymentMethod());
        bookingOrder.setPaymentGateway(form.getPaymentGatewayCode());
        bookingOrder.setGroup(form.getGroup());

        Map<String, Object> moreInfo = createInfoTicketProduct(form);
        bookingOrder.setMoreInfo(moreInfo);

        return bookingOrder;
    }

    @Override
    public TicketBookingDetailView getDetail(String bookingCode, String customerEmail, String orderCode, String langCode) {
        if (StringUtils.isNotBlank(orderCode)) {
            BookingOrder bookingOrder = bookingOrderRepository.findByOrderCode(orderCode);
            if (bookingOrder != null) {
                bookingCode = bookingOrder.getPartnerOrderCode();
                CreateBookingForm.Customer customer = Optional.ofNullable(bookingOrder.getMoreInfo().get(CUSTOMER_KEY))
                        .map(value -> objectMapper.convertValue(value, CreateBookingForm.Customer.class))
                        .orElse(null);
                assert customer != null;
                customerEmail = customer.getEmail();
            }
        }

        return ezCloudProxy.getTicketBookingDetail(bookingCode, customerEmail, langCode);
    }

    @Override
    public String cancelBooking(CancelBookingRequest request) {
        return ezCloudProxy.cancelBooking(request);
    }

    @Override
    public void confirmPayment(String orderCode, String transactionCode, String payDate, Integer status) {
        BookingOrder bookingOrder = bookingOrderRepository.findByOrderCode(orderCode);
        if (bookingOrder != null) {
            if (Objects.equals(status, PaymentStatus.SUCCESS.getValue())) {
                bookingOrder.setOrderStatus(BookingOrderStatus.PAID.getValue());
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
                LocalDateTime dateTime = LocalDateTime.parse(payDate, formatter);
                bookingOrder.setPaymentDate(dateTime);
                bookingOrder.setPaymentTransactionNo(transactionCode);

                Map<String, Object> moreInfo = bookingOrder.getMoreInfo();

                CreateBookingForm.Customer customer = Optional.ofNullable(moreInfo.get(CUSTOMER_KEY))
                        .map(value -> objectMapper.convertValue(value, CreateBookingForm.Customer.class))
                        .orElse(null);

                ConfirmPaymentRequest request = new ConfirmPaymentRequest();
                request.setBookingCode(bookingOrder.getPartnerOrderCode());
                request.setAmount(bookingOrder.getPaymentAmount());
                request.setPaymentMethod("TRANSFER");

                assert customer != null;
                request.setCustomerEmail(customer.getEmail());
                //Ez markup price
                float markUpPrice = Float.parseFloat(ezMarkupPricePercent);
                if (markUpPrice > 0) {
                    request.setAmount(PriceUtils.removeMakeupPrice(request.getAmount(), ezMarkupPricePercent));
                }

                ezCloudProxy.confirmPayment(request);
            } else {
                bookingOrder.setCancelAvailableAt(null);
            }
            bookingOrderRepository.save(bookingOrder);
        }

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
                    bookingOrder.getMoreInfo().put("issuedTicket", true);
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
                            && !bookingOrder.getOrderStatus().equals(BookingOrderStatus.COMPLETED.getValue())) {
                        Map<String, Object> moreInfo = bookingOrder.getMoreInfo();

                        CreateBookingForm.Customer customer = Optional.ofNullable(moreInfo.get(CUSTOMER_KEY))
                                .map(value -> objectMapper.convertValue(value, CreateBookingForm.Customer.class))
                                .orElse(null);

                        bookingOrder.setOrderStatus(BookingOrderStatus.CANCELED.getValue());
                        String reason = "Huỷ bởi đối tác";
                        bookingOrder.getMoreInfo().put("cancelReason", reason);

                        assert customer != null;

                        LocalDateTime cancelTime = LocalDateTime.now();

                        LocalDateTime endTime = cancelTime.plusDays(5);

                        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("d/M/yyyy");

                        String timeRefund = "từ " + cancelTime.format(formatter) + " - " + endTime.format(formatter);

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
    public CartView addToCart(AddTicketCartForm request) {
        JwtUser user = jwtUserService.getUser();
        Cart cart = cartRepository.findByUserId(user.getId());

        if (!request.getType().equals(Constant.ProductType.TICKET)) {
            return createCart(cart, request);
        }

        if (cart == null) {
            Cart.Item newItem = createNewItem(request);

            validateTicketLimit(newItem);
            newItem.setUpdatedAt(LocalDateTime.now());

            return cartService.addCart(Collections.singletonList(newItem));
        }

        Cart.Item existedItem = cart.getItems().stream()
                .filter(i -> Objects.equals(i.getMoreInfo().get(SITE_ID), request.getSiteId())
                        && Objects.equals(i.getMoreInfo().get(CHECK_IN_DATE), request.getCheckInDate()))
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

    private CartView createCart(Cart cart, AddTicketCartForm request) {
        if (cart == null) {
            Cart.Item newItem = createNewItemProduct(request);

            newItem.setUpdatedAt(LocalDateTime.now());

            return cartService.addCart(Collections.singletonList(newItem));
        }

        Cart.Item existedItem = cart.getItems().stream()
                .filter(i -> {
                    CreateBookingForm.Order order =
                            (CreateBookingForm.Order) i.getMoreInfo().get(ORDERS);

                    if (order == null) return false;

                    var req = request.getOrders().getFirst();

                    return Objects.equals(order.getProductId(), req.getProductId())
                            && Objects.equals(order.getPackageId(), req.getPackageId())
                            && Objects.equals(order.getCheckInDate(), req.getCheckInDate());
                })
                .findFirst()
                .orElse(null);

        if (existedItem == null) {
            Cart.Item newItem = createNewItemProduct(request);

            newItem.setUpdatedAt(LocalDateTime.now());

            return cartService.addCart(Collections.singletonList(newItem));
        }
        CreateBookingForm.Order rawList =
                (CreateBookingForm.Order) existedItem.getMoreInfo().get(ORDERS);

        List<CreateBookingForm.Order> existedList = new ArrayList<>(Collections.singleton(rawList));

        for (CreateBookingForm.Order newTicket : request.getOrders()) {
            CreateBookingForm.Order matched = existedList.stream()
                    .filter(t -> Objects.equals(t.getProductId(), newTicket.getProductId())
                            && Objects.equals(t.getPackageId(), newTicket.getPackageId())
                            && Objects.equals(t.getCheckInDate(), newTicket.getCheckInDate()))
                    .findFirst()
                    .orElse(null);

            if (matched != null) {
                matched = modelMapper.map(newTicket, CreateBookingForm.Order.class);
                existedList = new ArrayList<>(Collections.singleton(matched));
            } else {
                existedList.add(newTicket);
            }
        }
        existedItem.getMoreInfo().put(ORDERS, existedList.getFirst());

        existedItem.setUpdatedAt(LocalDateTime.now());

        return cartService.addCart(Collections.singletonList(existedItem));
    }

    private String createPaymentInfo(CreateBookingForm form, String orderCode, Long userId,
                                     String username) {
        CreatePaymentForm createPaymentForm = new CreatePaymentForm();
        createPaymentForm.setUsername(username);
        createPaymentForm.setUserId(userId);
        if (form.getPaymentGatewayCode().equals("VNP")) {
            createPaymentForm.setPaymentGWCode("VNPV2");
        }
        createPaymentForm.setPaymentMethodCode(form.getPaymentMethod());
        createPaymentForm.setOrderType(form.getType());
        createPaymentForm.setEmail(form.getCustomer().getEmail());
        createPaymentForm.setAmount(form.getPaymentAmount().longValue());
        createPaymentForm.setDiscount(0L);
        createPaymentForm.setMobile(form.getCustomer().getPhone());
        createPaymentForm.setFullname(form.getCustomer().getName());
        createPaymentForm.setLangCode(form.getLangCode() == null ? "vi" : form.getLangCode());
        createPaymentForm.setOrderInfo(form.getBookingName());
        createPaymentForm.setOrderCode(orderCode);
        createPaymentForm.setChannel(form.getChannel());

        PaymentLog paymentLog = new PaymentLog();
        paymentLog.setOrderCode(orderCode);
        paymentLog.setStatus(PaymentStatus.PENDING.getValue());
        paymentLog.setUserId(userId);
        paymentLog.setTotalPrice(form.getPaymentAmount());
        paymentLog.setOrders(List.of(orderCode));
        paymentLogRepository.save(paymentLog);

        return paymentProxy.createPayment(createPaymentForm);
    }

    private String generateOrderCode() {
        String orderCode = "";
        int maxAttempts = 100;
        int attempts = 0;
        do {
            if (attempts++ > maxAttempts) {
                throw new NVException(ErrorCode.CANNOT_GENERATE_ORDER_CODE);
            }
            orderCode = StringUtilCustom.generateCode();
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
        item.setType(TICKET);
        item.setQuantity(1);

        Map<String, Object> more = new HashMap<>();
        more.put(CHECK_IN_DATE, request.getCheckInDate());
        more.put(SITE_ID, request.getSiteId());
        more.put("siteName", request.getSiteName());
        more.put(TICKET_LIST, new ArrayList<>(request.getTickets()));

        PartnerMapping mapping = partnerMappingRepository
                .findByPartnerEntityIdAndLocalEntityType(request.getSiteId().longValue(), TICKET_SITE);

        Long localEntityId = Optional.ofNullable(mapping)
                .map(PartnerMapping::getLocalEntityId)
                .orElse(null);

        if (localEntityId != null) {
            ticketSiteRepository.findById(localEntityId)
                    .ifPresent(ticketSite -> more.put("typeName", ticketSite.getTypeName()));
        }

        item.setMoreInfo(more);

        item.setPrice(request.getTotalAmount());
        return item;
    }

    private Cart.Item createNewItemProduct(AddTicketCartForm request) {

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
        more.put(CHECK_IN_DATE, request.getOrders().getFirst().getCheckInDate());
        more.put(ORDERS, request.getOrders().getFirst());

        item.setMoreInfo(more);

        List<Cart.Coupon> coupons = request.getCoupons().stream().map(coupon -> modelMapper.map(coupon, Cart.Coupon.class)).toList();
        item.setCoupons(coupons);

        item.setPrice(request.getTotalAmount());
        return item;
    }

    private void mergeTickets(Cart.Item item, AddTicketCartForm request) {
        List<?> rawList = (List<?>) item.getMoreInfo().get(TICKET_LIST);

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
        item.getMoreInfo().put(TICKET_LIST, existedList);
    }

    private double calculateItemTotal(Cart.Item item) {
        List<?> rawList = (List<?>) item.getMoreInfo().get(TICKET_LIST);

        List<CreateBookingForm.Ticket> tickets =
                rawList.stream()
                        .map(o -> objectMapper.convertValue(o, CreateBookingForm.Ticket.class))
                        .toList();
        return tickets.stream()
                .mapToDouble(t -> t.getPrice() * t.getQuantity())
                .sum();
    }

    private BookingTicketMailInfo buildEmailContent(BookingOrder bookingOrder, List<CreateBookingForm.Ticket> tickets) {
        BookingTicketMailInfo mailInfo = new BookingTicketMailInfo();
        CreateBookingForm.Customer customer = Optional.ofNullable(bookingOrder.getMoreInfo().get(CUSTOMER_KEY))
                .map(value -> objectMapper.convertValue(value, CreateBookingForm.Customer.class))
                .orElse(null);
        assert customer != null;
        mailInfo.setOrderCode(bookingOrder.getOrderCode());
        mailInfo.setEmail(customer.getEmail());
        LocalDate date = LocalDate.parse(bookingOrder.getMoreInfo().get(CHECK_IN_DATE).toString(),
                DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        String checkInDate = date.format(DateTimeFormatter.ofPattern("dd-MM-yyyy"));
        mailInfo.setCheckInDate(checkInDate);

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm - dd/MM/yyyy");
        String paymentDeadLine = bookingOrder.getCreatedAt().plusDays(1).format(formatter);
        mailInfo.setPaymentDeadline(paymentDeadLine);

        String ticketDetail = tickets.stream()
                .map(t -> String.format("%s (x%d)", t.getTitle(), t.getQuantity()))
                .collect(Collectors.joining(" - "));
        mailInfo.setTicketDetail(ticketDetail);
        mailInfo.setServiceName(tickets.getFirst().getServiceGroupTitle());

        DecimalFormat df = new DecimalFormat("#,###");
        String formattedPrice = df.format(bookingOrder.getPaymentAmount()).replace(",", ".");

        mailInfo.setTotalPrice(formattedPrice);
        BookingOrderStatus status = BookingOrderStatus.valueOf(bookingOrder.getOrderStatus());
        mailInfo.setStatus(status.getVietnamese());
        return mailInfo;
    }


    private void validateTicketLimit(Cart.Item item) {
        List<?> rawTicketList = (List<?>) item.getMoreInfo().get(TICKET_LIST);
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

        CreateBookingForm.Customer customer = Optional.ofNullable(bookingOrder.getMoreInfo().get(CUSTOMER_KEY))
                .map(value -> objectMapper.convertValue(value, CreateBookingForm.Customer.class))
                .orElse(null);
        assert customer != null;
        successMailInfo.setOrderCode(bookingOrder.getOrderCode());
        successMailInfo.setEmail(customer.getEmail());
        successMailInfo.setCustomerName(customer.getName());
        successMailInfo.setTransactionNo(bookingOrder.getPaymentTransactionNo());

        DecimalFormat df = new DecimalFormat("#,###");
        String formattedPrice = df.format(bookingOrder.getPaymentAmount()).replace(",", ".");
        successMailInfo.setPaymentAmount(formattedPrice);

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm - dd/MM/yyyy");
        String paymentDate = bookingOrder.getPaymentDate().format(formatter);
        successMailInfo.setPaymentDate(paymentDate);
        successMailInfo.setPaymentMethod(bookingOrder.getPaymentMethod());

        Map<String, Object> bookingInfo = bookingOrder.getMoreInfo();

        List<?> rawItems = (List<?>) bookingInfo.get(TICKET_LIST);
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

        LocalDate date = LocalDate.parse(bookingOrder.getMoreInfo().get(CHECK_IN_DATE).toString(),
                DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        String checkInDate = date.format(DateTimeFormatter.ofPattern("dd-MM-yyyy"));
        successMailInfo.setCheckInDate(checkInDate);

        successMailInfo.setSiteAddress(bookingInfo.get("address").toString());
        PartnerMapping mapping = partnerMappingRepository
                .findByPartnerEntityIdAndLocalEntityType(((Number) bookingInfo.get(SITE_ID)).longValue(), TICKET_SITE);

        Long localEntityId = Optional.ofNullable(mapping)
                .map(PartnerMapping::getLocalEntityId)
                .orElse(null);

        if (localEntityId != null) {
            ticketSiteRepository.findById(localEntityId)
                    .ifPresent(ticketSite -> successMailInfo.setSiteTime(ticketSite.getOpeningTime() + " - " + ticketSite.getClosingTime()));
        }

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
        newUrl = cdnUrl + "/" + newUrl;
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

}
