package com.nv.bookingservice.service.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nv.bookingservice.api.forms.CreatePaymentForm;
import com.nv.bookingservice.api.forms.NotificationForm;
import com.nv.bookingservice.api.forms.RefundRequestForm;
import com.nv.bookingservice.api.forms.dto.ObjectPriceDto;
import com.nv.bookingservice.api.forms.ticket.BookingTicketMailInfo;
import com.nv.bookingservice.api.forms.ticket.CreateBookingForm;
import com.nv.bookingservice.api.forms.ticket.CreatePaymentImpl;
import com.nv.bookingservice.api.view.OrderView;
import com.nv.bookingservice.api.view.PaymentInfoView;
import com.nv.bookingservice.api.view.order.RefundRequestView;
import com.nv.bookingservice.api.view.product.PackageSurchargeView;
import com.nv.bookingservice.infrastructure.config.ApplicationConfig;
import com.nv.bookingservice.infrastructure.constants.*;
import com.nv.bookingservice.infrastructure.exception.NVException;
import com.nv.bookingservice.infrastructure.ezcloud.payload.request.CancelBookingRequest;
import com.nv.bookingservice.infrastructure.object.JwtUser;
import com.nv.bookingservice.infrastructure.proxy.EzCloudProxy;
import com.nv.bookingservice.infrastructure.proxy.PaymentProxy;
import com.nv.bookingservice.infrastructure.vntrip.constants.BookingType;
import com.nv.bookingservice.model.MailTemplate;
import com.nv.bookingservice.model.document.*;
import com.nv.bookingservice.repositories.MailTemplateRepository;
import com.nv.bookingservice.repositories.PaymentLogRepository;
import com.nv.bookingservice.repositories.nosql.BookingOrderCustomerRepository;
import com.nv.bookingservice.repositories.nosql.BookingOrderRepository;
import com.nv.bookingservice.repositories.nosql.BookingRepositoryCustom;
import com.nv.bookingservice.repositories.nosql.RefundRequestRepository;
import com.nv.bookingservice.repositories.product.ObjectPriceRepository;
import com.nv.bookingservice.repositories.product.ProductPackageProgramRepository;
import com.nv.bookingservice.service.*;
import com.nv.bookingservice.service.order.SysBookingOrderService;
import com.nv.bookingservice.utils.StringUtilCustom;
import com.nv.bookingservice.utils.ValidationUtils;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author Tieppv
 * @date 10/31/2025 - 12:37 AM
 * Description:
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {
    private final BookingOrderRepository bookingOrderRepository;
    private final BookingRepositoryCustom bookingOrderRepositoryCustom;
    private final JwtUserService jwtUserService;
    private final ModelMapper modelMapper;
    private final PaymentLogRepository paymentLogRepository;
    private final ObjectMapper objectMapper;
    private final PaymentProxy paymentProxy;
    private final TicketBookingService ticketBookingService;
    private final MailTemplateService mailTemplateService;
    private final EzCloudProxy ezCloudProxy;
    private final MailService mailService;
    private final PaymentService paymentService;
    private final NotificationService notificationService;
    private final ApplicationConfig applicationConfig;

    private final MailTemplateRepository mailTemplateRepository;
    private final ProductPackageProgramRepository productPackageProgramRepository;
    private final ObjectPriceRepository objectPriceRepository;
    private final BookingOrderCustomerRepository bookingOrderCustomerRepository;
    private final RefundRequestRepository refundRequestRepository;

    @Override
    public Page<OrderView> search(String orderName, List<String> orderStatus, String orderType, String langCode, Integer page, Integer size) {
        JwtUser user = jwtUserService.getUser();
        Page<BookingOrder> result = bookingOrderRepositoryCustom.searchOrders(user.getId(), orderName, orderStatus, orderType, PageRequest.of(page, size));
        if (!CollectionUtils.isEmpty(result.getContent())) {
            List<OrderView> orderViews = new ArrayList<>();
            result.getContent().forEach(o -> {
                OrderView orderView = new OrderView();
                modelMapper.map(o, orderView);
                Map<String, Object> orderInfo = o.getMoreInfo();
                Map<String, Object> moreInfo = new HashMap<>();
                if (orderInfo != null) {
                    List<CreateBookingForm.Order> orders = objectMapper.convertValue(orderInfo.get(Constant.KeyAvailable.ORDERS), new TypeReference<>() {});
                    CreateBookingForm.Order order = orders.getFirst();
                    Map<String, CreateBookingForm.Ticket> ticketMap = orders.stream()
                            .filter(of -> order.getTickets() != null)
                            .flatMap(of -> order.getTickets().stream())
                            .collect(Collectors.toMap(
                                    ticket -> normalize(ticket.getFirstName())
                                            + "_"
                                            + normalize(ticket.getLastName())
                                            + "_"
                                            + ticket.getDateOfBirth(),
                                    Function.identity(),
                                    (oldValue, newValue) -> oldValue
                            ));
                    Map<Long, PackageSurchargeView.SurchargeChildView> surchargeMap = orders.stream()
                            .filter(of -> order.getSurcharges() != null)
                            .flatMap(of -> order.getSurcharges().stream())
                            .collect(Collectors.toMap(
                                    PackageSurchargeView.SurchargeChildView::getSurchargeId,
                                    Function.identity(),
                                    (oldValue, newValue) -> oldValue
                            ));
                    orderView.setOrderName(order.getProductName());
                    moreInfo.put("productType", order.getProductType());
                    moreInfo.put("thumbnail", applicationConfig.getCdnUrl() + order.getThumbnail());
                    moreInfo.put("checkInDate", order.getCheckInDate());
                    moreInfo.put("ticketQuantity", orderInfo.get("ticketQuantity"));
                    moreInfo.put("tickets", new ArrayList<>(ticketMap.values()));
                    moreInfo.put("surcharges", new ArrayList<>(surchargeMap.values()));
                    moreInfo.put("cancelUnit", order.getCancelUnit());
                    moreInfo.put("cancelDuration", order.getCancelDuration());
                    moreInfo.put("detailServiceUrl", StringUtilCustom.createLinkDetailProduct(applicationConfig, order.getProductType().getCode(), order.getProductId()));
                    moreInfo.put("packageName", orders.stream().map(CreateBookingForm.Order::getPackageName).collect(Collectors.toSet()));
                    orderView.setMoreInfo(moreInfo);
                }
                orderViews.add(orderView);
            });
            return new PageImpl<>(orderViews, PageRequest.of(page, size), result.getTotalElements());
        }

        return new PageImpl<>(new ArrayList<>(), PageRequest.of(page, size), 0);
    }

    private String normalize(String value) {
        return value == null
                ? ""
                : value.trim();
    }

    @Override
    public OrderView getDetail(String orderCode, String langCode) {
        BookingOrder bookingOrder = bookingOrderRepository.findByOrderCode(orderCode);
        if (bookingOrder == null) throw new NVException(ErrorCode.ORDER_NOT_FOUND);

        return getOrderView(bookingOrder);
    }

    @Override
    public List<OrderView> getListDetail(String orderCode, String langCode) {
        PaymentLog paymentLog;
        if (orderCode.startsWith("CART_")) {
            paymentLog = paymentLogRepository.findFirstByOrderCodeOrderByCreatedAtDesc(orderCode);
        } else {
            paymentLog = paymentLogRepository.findByOrders(orderCode);
        }
        if (paymentLog == null) throw new NVException(ErrorCode.ORDER_NOT_FOUND);
        List<BookingOrder> bookingOrders = bookingOrderRepository.findAllByOrderCodeIn(paymentLog.getOrders());
        if (bookingOrders.isEmpty()) throw new NVException(ErrorCode.ORDER_NOT_FOUND);

        return bookingOrders.stream().map(this::getOrderView).toList();
    }

    private OrderView getOrderView(BookingOrder bo) {
        OrderView orderView = new OrderView();
        modelMapper.map(bo, orderView);

        orderView.setTotalPrice(bo.getTotalPrice().toPlainString());
        orderView.setPaymentAmount(bo.getPaymentAmount().toPlainString());
        String discountAmount = bo.getTotalPrice().compareTo(bo.getPaymentAmount()) < 0 ? "0" : bo.getTotalPrice().subtract(bo.getPaymentAmount()).toPlainString();
        Map<String, Object> moreInfo = bo.getMoreInfo();
        if (moreInfo != null && moreInfo.containsKey(Constant.KeyAvailable.ORDERS)) {
            List<CreateBookingForm.Order> orders1 = objectMapper.convertValue(moreInfo.get(Constant.KeyAvailable.ORDERS), new TypeReference<>() {
            });

            orders1.forEach(o -> {
                Map<String, Integer> currentOrderTicketSummary = new LinkedHashMap<>();
                orderView.setServiceStatus(ObjectUtils.isNotEmpty(bo.getServiceStatus()) ? bo.getServiceStatus() : null);
                List<CreateBookingForm.Ticket> tickets = o.getTickets();
                if (!CollectionUtils.isEmpty(tickets)) {
                    tickets.forEach(t -> {
                        int qty = (t.getQuantity() != null ? t.getQuantity() : 1);
                        currentOrderTicketSummary.put(t.getClassify(),
                                currentOrderTicketSummary.getOrDefault(t.getClassify(), 0) + qty);
                    });
                }
                String quantityTicketsText = currentOrderTicketSummary.entrySet().stream()
                        .map(entry -> entry.getKey() + " (x" + (entry.getValue() < 10 ? "0" + entry.getValue() : entry.getValue()) + ")")
                        .collect(Collectors.joining(" - "));
                o.setQuantityTicketsText(quantityTicketsText);
            });
            moreInfo.put("orders", orders1);
            moreInfo.put("discountAmount", discountAmount);
            if (bo.getOrderStatus().equals(BookingOrderStatus.CANCELED.getValue())) {
                Map<String, Object> cancelInfo = objectMapper.convertValue(
                        moreInfo.getOrDefault("cancel_info", Collections.emptyMap()),
                        new TypeReference<>() {}
                );
                BookingOrderCustomer bookingOrderCustomer = bookingOrderCustomerRepository.findByOrderCode(bo.getOrderCode());
                if (bookingOrderCustomer != null) {
                    cancelInfo.put("orderCode", bookingOrderCustomer.getOrderCode());
                    cancelInfo.put("transactionCode", bookingOrderCustomer.getTransactionCode());
                    cancelInfo.put("paymentAmount", bookingOrderCustomer.getPaymentAmount());
                    InfoCustomer infoCustomer = bookingOrderCustomer.getInfoCustomer();
                    if (infoCustomer != null) {
                        cancelInfo.put("nameBank", infoCustomer.getNameBank());
                        cancelInfo.put("branchBank", infoCustomer.getBranchBank());
                        cancelInfo.put("numberBank", infoCustomer.getNumberBank());
                        cancelInfo.put("userNameBank", infoCustomer.getUserNameBank());
                    }
                }
                moreInfo.put("cancel_info", cancelInfo);
            }
            Map<String, Object> updatedMoreInfo = new HashMap<>(moreInfo);
            updatedMoreInfo.put(Constant.KeyAvailable.ORDERS, orders1);
            orderView.setMoreInfo(updatedMoreInfo);
            orderView.setFiles(bo.getFiles() == null || bo.getFiles().isEmpty() ? new ArrayList<>() : bo.getFiles().stream().map(f -> applicationConfig.getCdnUrl() + "/service/" + f.getUrl()).toList());
        }
        return orderView;
    }

    @Override
    public PaymentInfoView getPaymentInfo(String orderCode, String langCode) {
        BookingOrder bookingOrder = bookingOrderRepository.findByOrderCode(orderCode);
        if (bookingOrder == null) throw new NVException(ErrorCode.ORDER_NOT_FOUND);

        PaymentLog paymentLog = paymentLogRepository.findFirstByOrderCodeOrderByCreatedAtDesc(orderCode);

        List<BookingOrder> orders;
        if (paymentLog != null) {
            orders = bookingOrderRepository.findAllByOrderCodeIn(paymentLog.getOrders());
        } else {
            orders = List.of(bookingOrder);
        }

        PaymentInfoView paymentInfoView = new PaymentInfoView();
        paymentInfoView.setTotalAmount(bookingOrder.getTotalPrice());
        paymentInfoView.setCreatedAt(paymentLog != null ? paymentLog.getCreatedAt() : bookingOrder.getCreatedAt());
        paymentInfoView.setPaymentDate(paymentLog != null ? paymentLog.getPaymentDate() : bookingOrder.getPaymentDate());
        paymentInfoView.setPaymentAmount(bookingOrder.getPaymentAmount());
        paymentInfoView.setPaymentGateway(bookingOrder.getPaymentGateway());
        paymentInfoView.setPaymentMethod(bookingOrder.getPaymentMethod());
        paymentInfoView.setPaymentStatus(paymentLog != null ? paymentLog.getStatus() : 0);
        paymentInfoView.setPaymentTransactionNo(bookingOrder.getPaymentTransactionNo());

        Map<String, Object> moreInfo = bookingOrder.getMoreInfo();

        CreateBookingForm.Customer customer = Optional.ofNullable(moreInfo.get(Constant.KeyAvailable.CUSTOMER_KEY)).map(value -> objectMapper.convertValue(value, CreateBookingForm.Customer.class)).orElse(null);
        paymentInfoView.setCustomer(customer);
        paymentInfoView.setNote(ObjectUtils.defaultIfNull((String) moreInfo.get("note"), null));

        Map<String, Object> data = new HashMap<>();
        List<Map<String, Object>> moreInfoList = new ArrayList<>();
        orders.forEach(order -> {
            Map<String, Object> map = order.getMoreInfo();
            map.remove(Constant.KeyAvailable.CUSTOMER_KEY);
            moreInfoList.add(map);
        });
        data.put("details", moreInfoList);
        paymentInfoView.setMoreInfo(data);

        return paymentInfoView;
    }

    @Override
    public Map<String, Object> paymentAgain(String orderCode, String langCode) {
        BookingOrder bookingOrder = bookingOrderRepository.findByOrderCode(orderCode);
        if (bookingOrder == null) {
            throw new NVException(ErrorCode.BOOKING_NOT_FOUND);
        }

        JwtUser user = jwtUserService.getUser();
        if (user == null || !Objects.equals(user.getId(), bookingOrder.getUserId())) {
            throw new NVException(ErrorCode.PAYMENT_NOT_FOUND);
        }

        LocalDateTime now = LocalDateTime.now();

        if (bookingOrder.getCancelAvailableAt() != null && now.isBefore(bookingOrder.getCancelAvailableAt())) {
            throw new NVException(ErrorCode.ORDER_IN_PAYMENT_SESSION);
        }
        Map<String, Object> data = new HashMap<>();
        String paymentData;
        if (bookingOrder.getOrderType().equals(BookingType.PRODUCT.getValue())) {
            CreateBookingForm.Customer customer = objectMapper.convertValue(bookingOrder.getMoreInfo().get(Constant.KeyAvailable.CUSTOMER_KEY), CreateBookingForm.Customer.class);
            CreatePaymentImpl createPayment = CreatePaymentImpl.builder()
                    .paymentGatewayCode(bookingOrder.getPaymentGateway())
                    .paymentMethod(bookingOrder.getPaymentMethod())
                    .type(bookingOrder.getOrderType())
                    .customer(customer)
                    .paymentAmount(bookingOrder.getPaymentAmount())
                    .lang(langCode)
                    .channel(bookingOrder.getChannel())
                    .build();
            paymentData = paymentService.createPaymentInfo(createPayment, orderCode, user.getId(), user.getUsername(), true);
        } else {
            PaymentLog paymentLog = new PaymentLog();
            paymentLog.setOrderCode(orderCode);
            paymentLog.setStatus(PaymentStatus.PENDING.getValue());
            paymentLog.setUserId(user.getId());
            paymentLog.setTotalPrice(bookingOrder.getPaymentAmount());
            paymentLog.setOrders(List.of(orderCode));
            paymentLogRepository.save(paymentLog);

            Map<String, Object> moreInfo = bookingOrder.getMoreInfo();

            CreateBookingForm.Customer customer = Optional.ofNullable(moreInfo.get(Constant.KeyAvailable.CUSTOMER_KEY))
                    .map(value -> objectMapper.convertValue(value, CreateBookingForm.Customer.class))
                    .orElse(null);

            CreatePaymentForm createPaymentForm = new CreatePaymentForm();
            createPaymentForm.setUsername(user.getUsername());
            createPaymentForm.setUserId(user.getId());
            if (bookingOrder.getPaymentGateway().equals("VNP")) {
                createPaymentForm.setPaymentGWCode("VNPV2");
            }
            createPaymentForm.setPaymentMethodCode(bookingOrder.getPaymentMethod());
            createPaymentForm.setOrderType(BookingType.TICKET.getValue());
            assert customer != null;
            createPaymentForm.setEmail(customer.getEmail());
            createPaymentForm.setAmount(paymentLog.getTotalPrice().longValue());
            createPaymentForm.setDiscount(0L);
            createPaymentForm.setMobile(customer.getPhone());
            createPaymentForm.setFullname(customer.getName());
            createPaymentForm.setLangCode(langCode == null ? "vi" : langCode);
            createPaymentForm.setOrderInfo(bookingOrder.getOrderName());
            createPaymentForm.setOrderCode(orderCode);
            createPaymentForm.setChannel(bookingOrder.getChannel());
            paymentData = paymentProxy.createPayment(createPaymentForm);
            bookingOrder.setCancelAvailableAt(now.plusMinutes(16));
            bookingOrderRepository.save(bookingOrder);
        }
        data.put("paymentData", paymentData);
        data.put("orderCode", bookingOrder.getOrderCode());
        return data;
    }

    private final SysBookingOrderService sysBookingOrderService;

    @Override
    @Transactional(rollbackOn = Exception.class)
    public String cancelOrder(String orderCode, String reason, String langCode) {
        JwtUser jwtUser = jwtUserService.getUser();
        LocalDateTime now = LocalDateTime.now();
        List<BookingOrder> bookingOrders = new ArrayList<>();
        if (orderCode.startsWith("CART_")) {
            PaymentLog paymentLog = paymentLogRepository.findFirstByOrderCodeOrderByCreatedAtDesc(orderCode);
            bookingOrders = bookingOrderRepository.findAllByOrderCodeIn(paymentLog.getOrders());
            if (bookingOrders.isEmpty()) throw new NVException(ErrorCode.ORDER_NOT_FOUND);
        } else {
            BookingOrder bookingOrder = bookingOrderRepository.findByOrderCode(orderCode);
            if (bookingOrder == null) {
                throw new NVException(ErrorCode.BOOKING_NOT_FOUND);
            }
            bookingOrders.add(bookingOrder);
        }
        for (BookingOrder bookingOrder : bookingOrders) {
            if (!Objects.equals(bookingOrder.getUserId(), jwtUser.getId())) {
                throw new NVException(ErrorCode.UNAUTHORIZED_ACTION);
            }

            if (!bookingOrder.getPaymentStatus().equals(PaymentStatus.PENDING.getValue())
                    && (Objects.isNull(reason) || reason.trim().isEmpty())) {
                throw new NVException(ErrorCode.CANCEL_REASON_REQUIRED);
            }

            if (bookingOrder.getCancelAvailableAt() != null && LocalDateTime.now().isBefore(bookingOrder.getCancelAvailableAt())) {
                throw new NVException(ErrorCode.ORDER_IN_PAYMENT_SESSION);
            }

            bookingOrder.setOrderStatus(BookingOrderStatus.CANCELED.getValue());
            Map<String, Object> moreInfo = bookingOrder.getMoreInfo();
            Map<String, Object> cancelInfo = new HashMap<>();
            cancelInfo.put(Constant.KeyAvailable.REASON, reason);
            cancelInfo.put(Constant.KeyAvailable.REQUEST_DATE, now);
            cancelInfo.put(Constant.KeyAvailable.TYPE, "CUSTOMER");
            cancelInfo.put(Constant.KeyAvailable.ID_USER_REQUEST, jwtUser.getId());
            moreInfo.put("cancel_info", cancelInfo);


            bookingOrder.setMoreInfo(moreInfo);

            CreateBookingForm.Customer customer = Optional.ofNullable(bookingOrder.getMoreInfo().get(Constant.KeyAvailable.CUSTOMER_KEY)).map(value -> objectMapper.convertValue(value, CreateBookingForm.Customer.class)).orElse(null);

            if (bookingOrder.getOrderType().equals(BookingType.TICKET.getValue())) {
                bookingOrder.setPaymentDeadline(null);

                assert customer != null;

                if (reason.length() > 255) {
                    throw new NVException(ErrorCode.REASON_MAX_255_CHARACTER);
                }


                if (bookingOrder.getPartnerOrderCode() != null) {
                    CancelBookingRequest cancelBookingRequest = new CancelBookingRequest();
                    cancelBookingRequest.setBookingCode(bookingOrder.getPartnerOrderCode());
                    cancelBookingRequest.setCustomerEmail(customer.getEmail());
                    cancelBookingRequest.setNote(reason);
                    ezCloudProxy.cancelBooking(cancelBookingRequest);
                }

                LocalDateTime cancelTime = LocalDateTime.now();

                LocalDateTime endTime = cancelTime.plusDays(5);

                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("d/M/yyyy");

                String timeRefund = "từ " + cancelTime.format(formatter) + " - " + endTime.format(formatter);

                mailService.sendMailOrderTicketCanceled(customer.getName(), customer.getEmail(), bookingOrder.getOrderCode(), reason, timeRefund);
            } else {
                List<CreateBookingForm.Order> orders = objectMapper.convertValue(bookingOrder.getMoreInfo().get(Constant.KeyAvailable.ORDERS), new TypeReference<>() {
                });
                if (!List.of(Constant.ProductType.SPA, Constant.ProductType.TICKET).contains(orders.getFirst().getProductType().getCode())) {
                    orders.forEach(o -> {
                        ValidationUtils.validateExpireCancel(o.getCheckInDate(), o.getCancelUnit(), o.getCancelDuration(), bookingOrder.getPaymentStatus(), bookingOrder.getOrderStatus());
                        bookingOrder.setPaymentStatus(bookingOrder.getPaymentStatus() == 0 ? PaymentStatus.CANCELED.getValue() : PaymentStatus.AWAIT_REFUNDED.getValue());
                    });
                } else {
                    if (bookingOrder.getPaymentStatus() != 0)
                        throw new NVException(ErrorCode.CANCEL_FAIL_WITH_TICKET_SPA);
                    bookingOrder.setPaymentStatus(PaymentStatus.CANCELED.getValue());
                }
                sysBookingOrderService.saveBookingOrderCustomer(bookingOrder, LocalDateTime.now());

                // trả lại số lượng mà user đã đặt
                orders.forEach(order -> {
                    Long productId = order.getProductId();
                    Long productPackageId = order.getPackageId();
                    String hour = order.getHour();
                    String checkInDate = order.getCheckInDate();
                    List<CreateBookingForm.Ticket> tickets = order.getTickets();
                    Map<Long, Integer> mapQuantityTicket = tickets.stream()
                            .collect(Collectors.groupingBy(
                                    CreateBookingForm.Ticket::getIdClassify,
                                    Collectors.summingInt(CreateBookingForm.Ticket::getQuantity)
                            ));
                    List<ObjectPriceDto> objectPriceDtos = productPackageProgramRepository.findByProductIdAndProductPackageIdContainingAndStatus(productId, productPackageId, LocalDate.parse(checkInDate), List.of(2), hour);
                    Map<Long, ObjectPriceDto> priceDtoMap = objectPriceDtos.stream().collect(Collectors.toMap(ObjectPriceDto::getObjectId, o -> o));
                    if (!objectPriceDtos.isEmpty()) {
                        for (Map.Entry<Long, Integer> entry : mapQuantityTicket.entrySet()) {
                            Integer quantity = entry.getValue();
                            Long idObject = entry.getKey();
                            ObjectPriceDto objectPriceDto = priceDtoMap.get(idObject);
                            if (objectPriceDto == null) {
                                log.error("Lỗi lấy object: {}", idObject);
                                throw new NVException(ErrorCode.SYSTEM_ERROR);
                            }
                            int updateSuccess = objectPriceRepository.updateQuantityById(objectPriceDto.getId(), quantity);
                            if (updateSuccess == 0) {
                                log.error("Lỗi lấy objectPrice: {}", objectPriceDto.getId());
                                throw new NVException(ErrorCode.SYSTEM_ERROR);
                            }
                        }
                    } else {
                        log.error("Lỗi cập nhật lại số lượng vé của: {} - tại: {} - vào: {} + {} - với: {} | {}", productId, productPackageId, checkInDate, hour, bookingOrder.getOrderCode(), tickets);
                        throw new NVException(ErrorCode.SYSTEM_ERROR);
                    }
                });
                MailTemplate mailTemplate = mailTemplateRepository.findByCode("USER_CANCEL");
                log.info("bookingOrder {}", bookingOrder);
                BookingTicketMailInfo mailInfo = mailTemplateService.buildEmailProduct(bookingOrder, orders, false);
                mailInfo.setPaymentStatus(PaymentStatus.CANCELED.getValue());
                mailService.sendMailPaymentOrder(mailTemplate, mailInfo);
            }
            bookingOrderRepository.save(bookingOrder);
        }
        return "CANCELLED";
    }

    @Override
    public void updatePaymentStatus(String orderCode, String orderId, String transactionId, String payDate, Integer status, Long amount, String paymentGateway) {
        LocalDateTime paymentDate;
        PaymentLog paymentLog = paymentLogRepository.findByOrders(orderCode);
        if (paymentLog == null) return;

        if (!Objects.equals(amount, paymentLog.getTotalPrice().longValue())) return;

        if (payDate != null) {
            DateTimeFormatter formatter;
            if ("VITAPAY".equalsIgnoreCase(paymentGateway)) {
                formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");
            } else {
                formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
            }
            log.info("Parse error: gateway={}, payDate={}", paymentGateway, payDate);
            paymentDate = LocalDateTime.parse(payDate, formatter);
            paymentLog.setPaymentDate(paymentDate);
        } else {
            paymentDate = null;
        }
        paymentLog.setStatus(status);
        paymentLog.setTransactionNo(transactionId);
        paymentLogRepository.save(paymentLog);

        List<BookingOrder> orders = bookingOrderRepository.findAllByOrderCodeIn(paymentLog.getOrders());
        if (!CollectionUtils.isEmpty(orders)) {
            orders.forEach(order -> ticketBookingService.confirmPayment(order, orderId, transactionId, payDate, status, paymentDate));
        }
        List<String> orderCodes = orders.stream().map(BookingOrder::getOrderCode).toList();
        String className = "OrderServiceImpl";
        String methodName = "UpdatePaymentStatus";
        List<Map<String, Object>> accounts = Collections.singletonList(Map.of("uuid", orders.getFirst().getUserId()));
        if (Objects.equals(status, PaymentStatus.SUCCESS.getValue())) {
            notificationService.sendExternalNotification(NotificationForm.builder()
                    .type(Constant.NotificationTypeSystem.CLIENT)
                    .code(Constant.NotificationCode.USER_PAYMENT_ORDER_SUCCESS)
                    .accounts(accounts)
                    .orderCodes(orderCodes)
                    .langCode("vi")
                    .info(String.join(" - ", List.of(className, methodName)))
                    .build());
        } else if (Objects.equals(status, PaymentStatus.CANCELED.getValue())) {
            notificationService.sendExternalNotification(NotificationForm.builder()
                    .type(Constant.NotificationTypeSystem.CLIENT)
                    .code(Constant.NotificationCode.USER_PAYMENT_ORDER_FAIL)
                    .accounts(accounts)
                    .orderCodes(orderCodes)
                    .langCode("vi")
                    .info(String.join(" - ", List.of(className, methodName)))
                    .build());
        }
    }

    @Override
    public RefundRequestView createRefundRequest(RefundRequestForm refundRequestForm) {
        JwtUser jwtUser = jwtUserService.getUser();
        BookingOrder bookingOrder = bookingOrderRepository.findByOrderCode(refundRequestForm.getOrderCode());
        if (bookingOrder == null) throw new NVException(ErrorCode.ORDER_NOT_FOUND);

        Map<String, Object> bookingOrderMoreInfoMoreInfo = bookingOrder.getMoreInfo();

        if (bookingOrderMoreInfoMoreInfo != null && bookingOrderMoreInfoMoreInfo.containsKey(Constant.KeyAvailable.ORDERS)) {
            List<CreateBookingForm.Order> orders = objectMapper.convertValue(bookingOrderMoreInfoMoreInfo.get(Constant.KeyAvailable.ORDERS), new TypeReference<>() {});
            if (isAllPackageRefundExist(orders, refundRequestForm.getPackageRefundList())) {
                bookingOrder.setOrderStatus(BookingOrderStatus.CANCELED.getValue());
                Map<String, Object> moreInfo = bookingOrder.getMoreInfo();
                Map<String, Object> cancelInfo = new HashMap<>();
                cancelInfo.put(Constant.KeyAvailable.REASON, refundRequestForm.getRefundReason());
                cancelInfo.put(Constant.KeyAvailable.REQUEST_DATE, LocalDateTime.now());
                cancelInfo.put(Constant.KeyAvailable.TYPE, "CUSTOMER");
                cancelInfo.put(Constant.KeyAvailable.ID_USER_REQUEST, jwtUser.getId());
                moreInfo.put("cancel_info", cancelInfo);
                bookingOrder.setMoreInfo(moreInfo);
            }
            bookingOrder.setPaymentStatus(PaymentStatus.AWAIT_REFUNDED.getValue());
            bookingOrderRepository.save(bookingOrder);
        }

        RefundRequest refundRequest = modelMapper.map(refundRequestForm, RefundRequest.class);

        refundRequest.setRefundAmount(refundRequestForm.getTotalRefund());

        Map<String, Object> moreInfo = new HashMap<>();

        moreInfo.put("packageRefundList", refundRequestForm.getPackageRefundList());

        refundRequest.setMoreInfo(moreInfo);

        refundRequest.setRequestCode(generateRefundRequestCode());

        if (refundRequest.getRefundBankAccountNumber() != null) {
            refundRequest.setStatus(RefundRequestStatus.AWAIT_PAYMENT.getValue());
        } else {
            refundRequest.setStatus(RefundRequestStatus.PENDING.getValue());
        }

        refundRequest.setCreatedBy(jwtUser.getUsername());
        refundRequest.setCreatedAt(LocalDateTime.now());
        refundRequestRepository.save(refundRequest);

        RefundRequestView refundRequestView = new RefundRequestView();
        refundRequestView.setId(refundRequest.getId());
        refundRequestView.setOrderCode(refundRequest.getOrderCode());
        refundRequestView.setRefundAmount(refundRequest.getRefundAmount());

        return refundRequestView;
    }

    private String generateRefundRequestCode() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("ddMMyy");
        String datePart = LocalDate.now().format(formatter);

        // Tìm code lớn nhất trong ngày
        String latestCode =
                refundRequestRepository.findTopByRequestCodeRegexOrderByRequestCodeDesc(
                        "^TTKH_" + datePart + "_\\d{5}$"
                );

        int nextNumber = 1;

        if (latestCode != null) {

            String[] parts = latestCode.split("_");

            if (parts.length == 3) {
                nextNumber = Integer.parseInt(parts[2]) + 1;
            }
        }

        if (nextNumber > 99999) {
            throw new RuntimeException("Đã vượt quá giới hạn mã trong ngày");
        }

        String newCode;

        do {
            String sequence = String.format("%05d", nextNumber);

            newCode = "TTKH" + "_" + datePart + "_" + sequence;

            nextNumber++;

        } while (refundRequestRepository.existsByRequestCode(newCode));

        return newCode;
    }

    private boolean isAllPackageRefundExist(
            List<CreateBookingForm.Order> orders,
            List<RefundRequestForm.PackageRefund> packageRefundList) {

        if (packageRefundList == null || packageRefundList.isEmpty()) {
            return true;
        }

        Set<Long> orderPackageIds = orders.stream()
                .map(CreateBookingForm.Order::getPackageId)
                .collect(Collectors.toSet());

        return packageRefundList.stream()
                .allMatch(refund -> orderPackageIds.contains(refund.getPackageId()));
    }
}
