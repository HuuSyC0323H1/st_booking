package com.nv.bookingservice.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nv.bookingservice.api.forms.CreatePaymentForm;
import com.nv.bookingservice.api.forms.NotificationForm;
import com.nv.bookingservice.api.forms.ticket.CreateBookingForm;
import com.nv.bookingservice.api.view.OrderView;
import com.nv.bookingservice.api.view.PaymentInfoView;
import com.nv.bookingservice.infrastructure.constants.BookingOrderStatus;
import com.nv.bookingservice.infrastructure.constants.Constant;
import com.nv.bookingservice.infrastructure.constants.ErrorCode;
import com.nv.bookingservice.infrastructure.constants.PaymentStatus;
import com.nv.bookingservice.infrastructure.exception.NVException;
import com.nv.bookingservice.infrastructure.ezcloud.payload.request.CancelBookingRequest;
import com.nv.bookingservice.infrastructure.object.JwtUser;
import com.nv.bookingservice.infrastructure.proxy.EzCloudProxy;
import com.nv.bookingservice.infrastructure.proxy.PaymentProxy;
import com.nv.bookingservice.infrastructure.vntrip.constants.BookingType;
import com.nv.bookingservice.model.PartnerMapping;
import com.nv.bookingservice.model.document.BookingOrder;
import com.nv.bookingservice.model.document.PaymentLog;
import com.nv.bookingservice.repositories.PartnerMappingRepository;
import com.nv.bookingservice.repositories.PaymentLogRepository;
import com.nv.bookingservice.repositories.TicketSiteRepository;
import com.nv.bookingservice.repositories.nosql.BookingOrderRepository;
import com.nv.bookingservice.repositories.nosql.BookingOrderRepositoryCustom;
import com.nv.bookingservice.service.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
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
    private final BookingOrderRepositoryCustom bookingOrderRepositoryCustom;
    private final JwtUserService jwtUserService;
    private final ModelMapper modelMapper;
    private final PaymentLogRepository paymentLogRepository;
    private final ObjectMapper objectMapper;
    private final PaymentProxy paymentProxy;
    private final TicketBookingService ticketBookingService;
    private final EzCloudProxy ezCloudProxy;
    private final MailService mailService;
    private final PartnerMappingRepository partnerMappingRepository;
    private final TicketSiteRepository ticketSiteRepository;
    private final NotificationService notificationService;

    private static final String CUSTOMER_KEY = "customer";
    private static final String SITE_ID = "siteId";

    @Override
    public Page<OrderView> search(String orderName, List<String> orderStatus, String orderType, String langCode, Integer page, Integer size) {
        JwtUser user = jwtUserService.getUser();
        Page<BookingOrder> result = bookingOrderRepositoryCustom.searchOrders(user.getId(), orderName, orderStatus, orderType, PageRequest.of(page, size));
        if (!CollectionUtils.isEmpty(result.getContent())) {
            List<OrderView> orderViews = new ArrayList<>();
            result.getContent().forEach(order -> {
                OrderView orderView = new OrderView();
                modelMapper.map(order, orderView);
                if (orderView.getOrderType().equals(BookingType.TICKET.getValue())) {
                    Map<String, Object> orderInfo = order.getMoreInfo();
                    Map<String, Object> moreInfo = new HashMap<>();
                    if (orderInfo != null) {
                        moreInfo.put("address", orderInfo.get("address"));
                        moreInfo.put("ticketQuantity", orderInfo.get("ticketQuantity"));
                        moreInfo.put("issuedTicket", orderInfo.get("issuedTicket"));
                        moreInfo.put("checkInDate", orderInfo.get("checkInDate"));
                        moreInfo.put("image", orderInfo.get("image"));
                        moreInfo.put(SITE_ID, orderInfo.get(SITE_ID));

                        PartnerMapping mapping = partnerMappingRepository
                                .findByPartnerEntityIdAndLocalEntityType(((Number) orderInfo.get(SITE_ID)).longValue(), "TICKET_SITE");

                        Long localEntityId = Optional.ofNullable(mapping)
                                .map(PartnerMapping::getLocalEntityId)
                                .orElse(null);

                        if (localEntityId != null) {
                            ticketSiteRepository.findById(localEntityId)
                                    .ifPresent(ticketSite -> moreInfo.put("typeName", ticketSite.getTypeName()));
                        }
                        orderView.setMoreInfo(moreInfo);
                    }
                }
                orderViews.add(orderView);
            });
            return new PageImpl<>(orderViews, PageRequest.of(page, size), result.getTotalElements());
        }

        return new PageImpl<>(new ArrayList<>(), PageRequest.of(page, size), 0);
    }

    @Override
    public OrderView getDetail(String orderCode, String langCode) {
        BookingOrder bookingOrder = bookingOrderRepository.findByOrderCode(orderCode);
        if (orderCode == null) throw new NVException(ErrorCode.ORDER_NOT_FOUND);
        OrderView orderView = new OrderView();
        modelMapper.map(bookingOrder, orderView);
        if (orderView.getOrderType().equals(BookingType.TICKET.getValue())) {
            Map<String, Object> orderInfo = bookingOrder.getMoreInfo();
            if (orderInfo != null) {
                PartnerMapping mapping = partnerMappingRepository
                        .findByPartnerEntityIdAndLocalEntityType(((Number) orderInfo.get(SITE_ID)).longValue(), "TICKET_SITE");

                Long localEntityId = Optional.ofNullable(mapping)
                        .map(PartnerMapping::getLocalEntityId)
                        .orElse(null);

                if (localEntityId != null) {
                    ticketSiteRepository.findById(localEntityId)
                            .ifPresent(ticketSite -> orderInfo.put("typeName", ticketSite.getTypeName()));
                }
                orderView.setMoreInfo(orderInfo);
            }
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

        CreateBookingForm.Customer customer = Optional.ofNullable(moreInfo.get(CUSTOMER_KEY))
                .map(value -> objectMapper.convertValue(value, CreateBookingForm.Customer.class))
                .orElse(null);
        paymentInfoView.setCustomer(customer);
        paymentInfoView.setNote(ObjectUtils.defaultIfNull((String) moreInfo.get("note"), null));

        Map<String, Object> data = new HashMap<>();
        List<Map<String, Object>> moreInfoList = new ArrayList<>();
        orders.forEach(order -> {
            Map<String, Object> map = order.getMoreInfo();
            map.remove(CUSTOMER_KEY);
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

//        if (!bookingOrder.getOrderStatus().equals(BookingOrderStatus.AWAIT_PAYMENT.getValue())) {
//            throw new NVException(ErrorCode.CANNOT_PAY_AGAIN_ORDER);
//        }

        LocalDateTime now = LocalDateTime.now();

        if (bookingOrder.getCancelAvailableAt() != null && now.isBefore(bookingOrder.getCancelAvailableAt())) {
            throw new NVException(ErrorCode.ORDER_IN_PAYMENT_SESSION);
        }

        PaymentLog paymentLog = new PaymentLog();
        paymentLog.setOrderCode(orderCode);
        paymentLog.setStatus(PaymentStatus.PENDING.getValue());
        paymentLog.setUserId(user.getId());
        paymentLog.setTotalPrice(bookingOrder.getPaymentAmount());
        paymentLog.setOrders(List.of(orderCode));
        paymentLogRepository.save(paymentLog);

        Map<String, Object> data = new HashMap<>();

        Map<String, Object> moreInfo = bookingOrder.getMoreInfo();

        CreateBookingForm.Customer customer = Optional.ofNullable(moreInfo.get(CUSTOMER_KEY))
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
        createPaymentForm.setEmail(customer.getEmail());
        createPaymentForm.setAmount(paymentLog.getTotalPrice().longValue());
        createPaymentForm.setDiscount(0L);
        createPaymentForm.setMobile(customer.getPhone());
        createPaymentForm.setFullname(customer.getName());
        createPaymentForm.setLangCode(langCode == null ? "vi" : langCode);
        createPaymentForm.setOrderInfo(bookingOrder.getOrderName());
        createPaymentForm.setOrderCode(orderCode);
        createPaymentForm.setChannel(bookingOrder.getChannel());
        String paymentData = paymentProxy.createPayment(createPaymentForm);
        data.put("paymentData", paymentData);

        bookingOrder.setCancelAvailableAt(now.plusMinutes(16));
        bookingOrderRepository.save(bookingOrder);
        return data;
    }

    @Override
    public String cancelOrder(String orderCode, String reason, String langCode) {
        if (StringUtils.isBlank(reason)) {
            throw new NVException(ErrorCode.CANCEL_REASON_REQUIRED);
        }

        BookingOrder bookingOrder = bookingOrderRepository.findByOrderCode(orderCode);
        if (bookingOrder == null) {
            throw new NVException(ErrorCode.BOOKING_NOT_FOUND);
        }

        if (bookingOrder.getCancelAvailableAt() != null && LocalDateTime.now().isBefore(bookingOrder.getCancelAvailableAt())) {
            throw new NVException(ErrorCode.ORDER_IN_PAYMENT_SESSION);
        }

        JwtUser user = jwtUserService.getUser();
//        if (user == null || !Objects.equals(user.getId(), bookingOrder.getUserId())
//                || !bookingOrder.getOrderStatus().equals(BookingOrderStatus.AWAIT_PAYMENT.getValue())) {
//            throw new NVException(ErrorCode.CANNOT_CANCEL_ORDER);
//        }

        bookingOrder.setOrderStatus(BookingOrderStatus.CANCELED.getValue());
        bookingOrder.setPaymentDeadline(null);
        Map<String, Object> moreInfo = bookingOrder.getMoreInfo();
        moreInfo.put("cancelReason", reason);

        if (bookingOrder.getOrderType().equals(BookingType.TICKET.getValue())) {
            CreateBookingForm.Customer customer = Optional.ofNullable(bookingOrder.getMoreInfo().get(CUSTOMER_KEY))
                    .map(value -> objectMapper.convertValue(value, CreateBookingForm.Customer.class))
                    .orElse(null);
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

            mailService.sendMailOrderTicketCanceled(customer.getName(), customer.getEmail(),
                    bookingOrder.getOrderCode(), reason, timeRefund);
        }

        bookingOrderRepository.save(bookingOrder);
        return "CANCELLED";
    }

    @Override
    public void updatePaymentStatus(String orderCode, String transactionCode, String payDate, Integer status, Long amount) {
        PaymentLog paymentLog = paymentLogRepository.findFirstByOrderCodeOrderByCreatedAtDesc(orderCode);
        if (paymentLog == null) return;

        if (!Objects.equals(amount, paymentLog.getTotalPrice().longValue())) return;

        if (payDate != null) {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

            LocalDateTime paymentDate = LocalDateTime.parse(payDate, formatter);
            paymentLog.setPaymentDate(paymentDate);
        }
        paymentLog.setStatus(status);
        paymentLog.setTransactionNo(transactionCode);

        List<BookingOrder> orders = bookingOrderRepository.findAllByOrderCodeIn(paymentLog.getOrders());
        if (!CollectionUtils.isEmpty(orders)) {
            orders.forEach(order -> ticketBookingService.confirmPayment(order.getOrderCode(),
                    transactionCode, payDate, status));
        }
        paymentLogRepository.save(paymentLog);
        orders.stream().map(BookingOrder::getUserId).findFirst().ifPresent(userId -> {
            String className = this.getClass().getSimpleName();
            String methodName = Thread.currentThread().getStackTrace()[1].getMethodName();
            String orderCodeJoin = orders.stream().map(BookingOrder::getOrderCode).collect(Collectors.joining(", "));
            notificationService.sendExternalNotification(NotificationForm.builder()
                    .type(Constant.NotificationTypeSystem.CLIENT)
                    .code(Constant.NotificationCode.USER_PAYMENT_ORDER_SUCCESS)
                    .userId(userId)
                    .orderCode(orderCodeJoin)
                    .info(String.join(" - ", List.of(className, methodName)))
                    .build());
            ticketBookingService.findUserToolNotificationRecipient(orders, orderCodeJoin, className, methodName, false,
                    Constant.NotificationCode.ADMIN_ORDER_MERCHANT_CONFIRM, Constant.NotificationCode.MERCHANT_ORDER_CONFIRM_REQUEST);
        });
    }

}
