package com.nv.bookingservice.service.order.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nv.bookingservice.api.forms.order.BookingOrderCustomerConfirmForm;
import com.nv.bookingservice.api.forms.order.BookingOrderCustomerUpdateForm;
import com.nv.bookingservice.api.forms.ticket.CreateBookingForm;
import com.nv.bookingservice.api.view.PageResponse;
import com.nv.bookingservice.api.view.order.*;
import com.nv.bookingservice.api.view.user.MerchantRes;
import com.nv.bookingservice.api.view.user.UserInfo;
import com.nv.bookingservice.infrastructure.config.ApplicationConfig;
import com.nv.bookingservice.infrastructure.constants.*;
import com.nv.bookingservice.infrastructure.exception.NVException;
import com.nv.bookingservice.infrastructure.exception.ResourceNotFound;
import com.nv.bookingservice.infrastructure.proxy.UserProxy;
import com.nv.bookingservice.infrastructure.rabbitmq.producer.SendFileTransferProducer;
import com.nv.bookingservice.model.document.BookingOrder;
import com.nv.bookingservice.model.document.BookingOrderCustomer;
import com.nv.bookingservice.model.document.RefundRequest;
import com.nv.bookingservice.repositories.nosql.BookingOrderCustomerRepository;
import com.nv.bookingservice.repositories.nosql.BookingOrderRepository;
import com.nv.bookingservice.repositories.nosql.RefundRequestRepository;
import com.nv.bookingservice.service.order.SysBookingOrderCustomerService;
import com.nv.bookingservice.utils.DateUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.springframework.data.domain.*;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.lang.reflect.Type;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
@Slf4j
@Service
@RequiredArgsConstructor
public class SysBookingOrderCustomerServiceImpl implements SysBookingOrderCustomerService {

    private final MongoTemplate mongoTemplate;

    private final ModelMapper modelMapper;

    private final ObjectMapper objectMapper;

    private final BookingOrderCustomerRepository bookingOrderCustomerRepository;

    private final ApplicationConfig applicationConfig;

    private final SendFileTransferProducer sendFileTransferProducer;

    private final BookingOrderRepository bookingOrderRepository;

    private final SysBookingOrderServiceImpl sysBookingOrderServiceImpl;

    private final UserProxy userProxy;

    private final RefundRequestRepository reRefundRequestRepository;

    public BookingOrderCustomer findById(String orderId) throws ResourceNotFound {
        return bookingOrderCustomerRepository.findById(orderId).orElseThrow(() -> new ResourceNotFound(Message.NOT_FOUND));
    }

    @Override
    public Page<BookingOrderCustomerPageView> searchBookingOrderCustomer(String code,
                                                                         String orderCode,
                                                                         String startDate,
                                                                         String endDate,
                                                                         Integer status,
                                                                         Pageable pageable) {
        Query query = new Query();
        List<Criteria> rootCriteria = new ArrayList<>();

        if (StringUtils.hasText(code)) {
            rootCriteria.add(
                    Criteria.where("code")
                            .regex(code.trim(), "i")
            );
        }

        if (StringUtils.hasText(orderCode)) {
            rootCriteria.add(
                    Criteria.where("order_code")
                            .regex(orderCode.trim(), "i")
            );
        }

        if (status != null) {
            rootCriteria.add(
                    Criteria.where("status").is(status)
            );
        }

        if (StringUtils.hasText(startDate) && StringUtils.hasText(endDate)) {
            LocalDateTime startUpdated = DateUtils.formatToStartOfDay(startDate);
            LocalDateTime endUpdated = DateUtils.formatToEndOfDay(endDate);
            if (startUpdated.isAfter(endUpdated) || startUpdated.isAfter(LocalDateTime.now())){
                throw new NVException(ErrorCode.INVALID_TIME);
            }
            query.addCriteria(
                    Criteria.where("updated_at")
                            .gte(startUpdated)
                            .lte(endUpdated)
            );
        }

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
                        Sort.by(Sort.Direction.ASC, Constant.KeyAvailable.UPDATE_AT)
                )
        );
        List<BookingOrderCustomer> data = mongoTemplate.find(query, BookingOrderCustomer.class);
        long total = mongoTemplate.count(Query.of(query).limit(-1).skip(-1), BookingOrderCustomer.class);
        List<BookingOrderCustomerPageView> result = data.stream()
                .map(bookingOrderCustomer -> {
                    List<String> orderCodes = data.stream().map(BookingOrderCustomer::getOrderCode).toList();
                    BookingOrderCustomerPageView bookingOrderCustomerPageView = new BookingOrderCustomerPageView();
                    modelMapper.map(bookingOrderCustomer, bookingOrderCustomerPageView);
                    bookingOrderCustomerPageView.setTransactionInfo(StringUtils.hasText(bookingOrderCustomer.getTransactionInfo())
                            ? applicationConfig.getBucketService() + "/" + bookingOrderCustomer.getTransactionInfo() : null);
                    return bookingOrderCustomerPageView;
                })
                .toList();
        return new PageImpl<>(result, pageable, total);
    }

    @Override
    public BookingOrderCustomerView<BookingOrderItemView> detailBookingOrderCustomer(String id) throws ResourceNotFound {
        log.info("call api success");
        BookingOrderCustomer bookingOrderCustomer = this.findById(id);
        Type targetType = new TypeToken<BookingOrderCustomerView<BookingOrderItemView>>() {}.getType();
        BookingOrderCustomerView<BookingOrderItemView> bookingOrderCustomerView = modelMapper.map(bookingOrderCustomer, targetType);
        log.info("BookingOrderCustomerView {}",bookingOrderCustomerView);
        bookingOrderCustomerView.setTransactionInfo(StringUtils.hasText(bookingOrderCustomer.getTransactionInfo()) ? applicationConfig.getBucketService() + "/" + bookingOrderCustomer.getTransactionInfo() : null);

        BookingOrder bookingOrder = bookingOrderRepository.findByOrderCode(bookingOrderCustomer.getOrderCode());
        List<UserInfo> userInfos = userProxy.getUserId(List.of(bookingOrder.getUserId()));
        Map<Long, UserInfo> userInfoMap = userInfos.stream().collect(Collectors.toMap(UserInfo::getId, Function.identity()));
        UserInfo userInfo = userInfoMap.get(bookingOrder.getUserId());
        MerchantRes merchantRes = Optional.ofNullable(
                        userProxy.getMerchantByUUid(List.of(bookingOrder.getPartnerCode()))
                ).orElse(Collections.emptyList())
                .stream()
                .findFirst()
                .orElseThrow(() -> new NVException(Message.NOT_FOUND));
        List<CreateBookingForm.Order> orders = objectMapper.convertValue(bookingOrder.getMoreInfo().get(Constant.KeyAvailable.ORDERS), new TypeReference<>() {});
        BookingOrderItemView bookingOrderItemView = BookingOrderItemView.builder()
                .id(bookingOrder.getId())
                .orderCode(bookingOrder.getOrderCode())
                .createOrder(bookingOrder.getCreatedAt().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")))
                .productType(orders.getFirst().getProductType().getName())
                .nameMerchant(merchantRes.getName())
                .totalPrice(bookingOrder.getTotalPrice())
                .userName(userInfo != null ? userInfo.getFullname() : null)
                .build();
        bookingOrderCustomerView.setBookingOrderViews(PageResponse.<BookingOrderItemView>builder()
                        .page(0)
                        .totalPages(1)
                        .size(1)
                        .totalElements(1)
                        .content(Collections.singletonList(bookingOrderItemView))
                .build());
        return bookingOrderCustomerView;
    }

    @Override
    @Transactional
    public DetailRefundRequestView confirmBookingOrderCustomer(BookingOrderCustomerConfirmForm request) {
        RefundRequest refundRequest = reRefundRequestRepository.findById(request.getId())
                .orElseThrow(() -> new NVException(ErrorCode.REFUND_REQUEST_NOT_FOUND));

        refundRequest.setTransactionCode(request.getTransactionCode());
        refundRequest.setStatus(RefundRequestStatus.PAID.getValue());
        refundRequest.setUpdatedAt(LocalDateTime.now());

        if (StringUtils.hasText(request.getTransactionInfo())) {
            String pathFile = sendFileTransferProducer.transferFile(request.getTransactionInfo());
            if (StringUtils.hasText(pathFile)) {
                refundRequest.setTransactionInfo(pathFile);
//                refundRequest.setNameTransactionInfo(request.getNameTransactionInfo());
            }
        }

        reRefundRequestRepository.save(refundRequest);
        BookingOrder bookingOrders = bookingOrderRepository.findByOrderCode(refundRequest.getOrderCode());
        if (bookingOrders != null) {
            bookingOrders.setPaymentStatus(PaymentStatus.REFUNDED.getValue());
            bookingOrderRepository.save(bookingOrders);
        }
        return modelMapper.map(refundRequest, DetailRefundRequestView.class);
    }

    @Override
    public DetailRefundRequestView updateBookingOrderCustomer(BookingOrderCustomerUpdateForm request) {
        RefundRequest refundRequest = reRefundRequestRepository.findById(request.getId()).orElseThrow(() -> new NVException(ErrorCode.REFUND_REQUEST_NOT_FOUND));
        refundRequest.setRefundBankName(request.getBankName());
        refundRequest.setRefundBankBranch(request.getBankBranch());
        refundRequest.setRefundBankAccountNumber(request.getAccountNumber());
        refundRequest.setRefundBankAccountName(request.getAccountName());
        refundRequest.setStatus(RefundRequestStatus.AWAIT_PAYMENT.getValue());
        refundRequest.setUpdatedAt(LocalDateTime.now());
        reRefundRequestRepository.save(refundRequest);
        return modelMapper.map(refundRequest, DetailRefundRequestView.class);
    }

    @Override
    public Page<PageRefundRequestView> search(String requestCode, String orderCode, LocalDateTime startDate, LocalDateTime endDate, Integer status, Pageable pageable) {
        Page<RefundRequest> result = reRefundRequestRepository.search(requestCode, orderCode, startDate, endDate, status, pageable);
        List<PageRefundRequestView> pageRefundRequestViews = result.stream()
                .map(refundRequest -> {
                    PageRefundRequestView pageRefundRequestView = modelMapper.map(refundRequest, PageRefundRequestView.class);
                    pageRefundRequestView.setTransactionInfo(StringUtils.hasText(refundRequest.getTransactionInfo())
                            ? applicationConfig.getBucketService() + "/" + refundRequest.getTransactionInfo() : null);
                    BookingOrder bookingOrders = bookingOrderRepository.findByOrderCode(refundRequest.getOrderCode());
                    if (bookingOrders != null) {
                        pageRefundRequestView.setOrderAmount(bookingOrders.getTotalPrice().doubleValue());
                    }
                    return pageRefundRequestView;
                }).toList();
        return new PageImpl<>(pageRefundRequestViews, result.getPageable(), result.getTotalElements());
    }

    @Override
    public DetailRefundRequestView detail(String id) {
        RefundRequest request = reRefundRequestRepository.findById(id)
                .orElseThrow(() -> new NVException(ErrorCode.REFUND_REQUEST_NOT_FOUND));
        DetailRefundRequestView detailRefundRequestView = modelMapper.map(request, DetailRefundRequestView.class);

        detailRefundRequestView.setTransactionInfo(StringUtils.hasText(request.getTransactionInfo())
                ? applicationConfig.getBucketService() + "/" + request.getTransactionInfo() : null);

        BookingOrder bookingOrder = bookingOrderRepository.findByOrderCode(request.getOrderCode());

        if (bookingOrder == null) throw new NVException(ErrorCode.BOOKING_NOT_FOUND);
        detailRefundRequestView.setOrderAmount(bookingOrder.getTotalPrice().doubleValue());

        Map<String, Object> orderInfo = new HashMap<>();
        MerchantRes merchantRes = Optional.ofNullable(
                        userProxy.getMerchantByUUid(List.of(bookingOrder.getPartnerCode()))
                ).orElse(Collections.emptyList())
                .stream()
                .findFirst()
                .orElseThrow(() -> new NVException(Message.NOT_FOUND));
        orderInfo.put("merchantName", merchantRes.getName());
        orderInfo.put("createdDate", bookingOrder.getCreatedAt());

        List<UserInfo> userInfos = userProxy.getUserId(List.of(bookingOrder.getUserId()));
        Map<Long, UserInfo> userInfoMap = userInfos.stream().collect(Collectors.toMap(UserInfo::getId, Function.identity()));
        UserInfo userInfo = userInfoMap.get(bookingOrder.getUserId());
        orderInfo.put("userName", userInfo != null ? userInfo.getFullname() : null);

        List<CreateBookingForm.Order> orders = objectMapper.convertValue(bookingOrder.getMoreInfo().get(Constant.KeyAvailable.ORDERS), new TypeReference<>() {});

        orderInfo.put("serviceName", orders.getFirst().getProductType().getName());

        detailRefundRequestView.setOrderInfo(orderInfo);
        return detailRefundRequestView;
    }

    public Map<String, String> getMerchantNameMap(Query query) {
        List<BookingOrder> data = mongoTemplate.find(query, BookingOrder.class);
        return sysBookingOrderServiceImpl.getMerchantNameMap(data, TypeInfo.GET_NAME_MERCHANT.getValue());
    }


}