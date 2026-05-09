package com.nv.bookingservice.service.order.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nv.bookingservice.api.forms.order.BookingOrderMerchantConfirmForm;
import com.nv.bookingservice.api.forms.ticket.CreateBookingForm;
import com.nv.bookingservice.api.view.ResponseObject;
import com.nv.bookingservice.api.view.order.BookingOrderItemView;
import com.nv.bookingservice.api.view.order.BookingOrderMerchantPageView;
import com.nv.bookingservice.api.view.order.BookingOrderMerchantView;
import com.nv.bookingservice.api.view.order.InfoMerchantBankView;
import com.nv.bookingservice.api.view.user.MerchantRes;
import com.nv.bookingservice.api.view.user.UserInfo;
import com.nv.bookingservice.api.view.user.UsersInfoView;
import com.nv.bookingservice.infrastructure.config.ApplicationConfig;
import com.nv.bookingservice.infrastructure.constants.Constant;
import com.nv.bookingservice.infrastructure.constants.ErrorCode;
import com.nv.bookingservice.infrastructure.constants.Message;
import com.nv.bookingservice.infrastructure.constants.PaymentStatus;
import com.nv.bookingservice.infrastructure.exception.ResourceNotFound;
import com.nv.bookingservice.infrastructure.proxy.UserProxy;
import com.nv.bookingservice.infrastructure.rabbitmq.producer.SendFileTransferProducer;
import com.nv.bookingservice.model.document.BookingOrder;
import com.nv.bookingservice.model.document.BookingOrderMerchant;
import com.nv.bookingservice.repositories.nosql.BookingOrderMerchantRepository;
import com.nv.bookingservice.repositories.nosql.BookingOrderRepository;
import com.nv.bookingservice.service.order.SysBookingOrderMerchantService;
import com.nv.bookingservice.utils.DateUtils;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.*;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SysBookingOrderMerchantServiceImpl implements SysBookingOrderMerchantService {

    private final BookingOrderMerchantRepository bookingOrderMerchantRepository;

    private final MongoTemplate mongoTemplate;

    private final UserProxy userProxy;

    private final ApplicationConfig applicationConfig;

    private final ModelMapper modelMapper;

    private final SendFileTransferProducer sendFileTransferProducer;
    private final BookingOrderRepository bookingOrderRepository;
    private final ObjectMapper objectMapper;

    public BookingOrderMerchant findById(String orderId) throws ResourceNotFound {
        return bookingOrderMerchantRepository.findById(orderId).orElseThrow(() -> new ResourceNotFound(Message.NOT_FOUND));
    }

    @Override
    public Page<BookingOrderMerchantPageView> searchBookingOrderMerchant(String code,
                                                                         String transactionCode,
                                                                         String startDate,
                                                                         String endDate,
                                                                         Integer status,
                                                                         Pageable pageable) {
        Query query = new Query();
        List<Criteria> rootCriteria = new ArrayList<>();

        if (status != null) {
            rootCriteria.add(
                    Criteria.where("status").is(status)
            );
        }

        if (StringUtils.hasText(code)) {
            rootCriteria.add(
                    Criteria.where("code")
                            .regex(code, "i")
            );
        }

        if (StringUtils.hasText(startDate) && StringUtils.hasText(endDate)) {
            LocalDateTime startUpdated = DateUtils.formatToStartOfDay(startDate);
            LocalDateTime endUpdated = DateUtils.formatToEndOfDay(endDate);
            query.addCriteria(
                    Criteria.where(Constant.KeyAvailable.UPDATE_AT)
                            .gte(startUpdated)
                            .lte(endUpdated)
            );
        }

        if (StringUtils.hasText(transactionCode)) {
            rootCriteria.add(
                    Criteria.where(Constant.KeyAvailable.TRANSACTION_CODE)
                            .regex(transactionCode, "i")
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
        List<BookingOrderMerchant> data = mongoTemplate.find(query, BookingOrderMerchant.class);
        long total = mongoTemplate.count(Query.of(query).limit(-1).skip(-1), BookingOrderMerchant.class);
        Map<String, UsersInfoView> userInfoMap = this.getUsersByUuidAccount(data);
        List<BookingOrderMerchantPageView> result = data.stream()
                .map(bookingOrderCustomer -> {
                    BookingOrderMerchantPageView bookingOrderCustomerPageView = new BookingOrderMerchantPageView();
                    bookingOrderCustomerPageView.setId(bookingOrderCustomer.getId());
                    bookingOrderCustomerPageView.setCode(bookingOrderCustomer.getCode());
                    bookingOrderCustomerPageView.setTotalPrice(bookingOrderCustomer.getTotalPrice());
                    bookingOrderCustomerPageView.setTotalPriceMerchant(bookingOrderCustomer.getTotalPriceMerchant());
                    bookingOrderCustomerPageView.setTotalPriceUser(bookingOrderCustomer.getTotalPriceUser());
                    bookingOrderCustomerPageView.setStatus(bookingOrderCustomer.getStatus());
                    bookingOrderCustomerPageView.setCreatedAt(bookingOrderCustomer.getCreatedAt());
                    bookingOrderCustomerPageView.setUpdatedAt(bookingOrderCustomer.getUpdatedAt());
                    bookingOrderCustomerPageView.setTransactionCode(bookingOrderCustomer.getTransactionCode());
                    bookingOrderCustomerPageView.setTransactionInfo(StringUtils.hasText(bookingOrderCustomer.getTransactionInfo()) ? applicationConfig.getBucketService() + "/" + bookingOrderCustomer.getTransactionInfo() : null);
                    UsersInfoView usersInfoView = userInfoMap.getOrDefault(bookingOrderCustomer.getPartnerCode(), null);
                    if (usersInfoView != null) {
                        InfoMerchantBankView infoMerchantBankView = new InfoMerchantBankView();
                        infoMerchantBankView.setNameBank(usersInfoView.getNameBank());
                        infoMerchantBankView.setNumberBank(usersInfoView.getNumberBank());
                        infoMerchantBankView.setBranchBank(usersInfoView.getBranchBank());
                        infoMerchantBankView.setUserNameBank(usersInfoView.getUserNameBank());
                        bookingOrderCustomerPageView.setNameMerchant(usersInfoView.getName());
                        bookingOrderCustomerPageView.setInfoMerchantBank(infoMerchantBankView);
                    }
                    return bookingOrderCustomerPageView;
                })
                .toList();
        return new PageImpl<>(result, pageable, total);
    }

    private Map<String, UsersInfoView> getUsersByUuidAccount(List<BookingOrderMerchant> data) {
        if (data == null || data.isEmpty()) {
            return Collections.emptyMap();
        }
        Set<String> uuidMerchant = data.stream().map(BookingOrderMerchant::getPartnerCode).collect(Collectors.toSet());
        List<UsersInfoView> users = userProxy.getMerchantStructureUsersInfoView(new ArrayList<>(uuidMerchant));
        if (users == null || users.isEmpty()) {
            return Collections.emptyMap();
        }
        return users.stream()
                .filter(u -> StringUtils.hasText(u.getUuid()))
                .collect(Collectors.toMap(
                        UsersInfoView::getUuidMerchant,
                        Function.identity(),
                        (u1, u2) -> u1   // nếu trùng key, lấy bản ghi đầu
                ));
    }

    @Override
    public BookingOrderMerchantView detailBookingOrderMerchant(String id) throws ResourceNotFound {
        BookingOrderMerchant bookingOrderMerchant = this.findById(id);
        BookingOrderMerchantView bookingOrderMerchantView = modelMapper.map(bookingOrderMerchant, BookingOrderMerchantView.class);

        List<BookingOrder> bookingOrders = bookingOrderRepository.findAllByOrderCodeIn(bookingOrderMerchant.getOrderCode());
        Set<Long> userIds = bookingOrders.stream().map(BookingOrder::getUserId).collect(Collectors.toSet());
        List<UserInfo> userInfos = userProxy.getUserId(new ArrayList<>(userIds));
        Map<Long, UserInfo> userInfoMap = userInfos.stream().collect(Collectors.toMap(UserInfo::getId, Function.identity()));

        MerchantRes merchantRes = Optional.ofNullable(
                        userProxy.getMerchantByUUid(List.of(bookingOrderMerchant.getPartnerCode()))
                ).orElse(Collections.emptyList())
                .stream()
                .findFirst()
                .orElse(null);

        List<BookingOrderItemView> bookingOrderViews = bookingOrders.stream().map(b -> {
            BookingOrderItemView bookingOrderItemView = modelMapper.map(b, BookingOrderItemView.class);
            UserInfo userInfo = userInfoMap.get(b.getUserId());
            if (userInfo != null) {
                bookingOrderItemView.setUserName(userInfo.getFullname());
            }
            String dateTime = b.getCreatedAt().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
            bookingOrderItemView.setCreateOrder(dateTime);
            List<CreateBookingForm.Order> orders = objectMapper.convertValue(b.getMoreInfo().get(Constant.KeyAvailable.ORDERS), new TypeReference<>() {});
            bookingOrderItemView.setProductType(orders.getFirst().getProductType().getName());
            if (merchantRes != null) {
                bookingOrderItemView.setNameMerchant(merchantRes.getName());
            }
            bookingOrderItemView.setTotalPrice(b.getTotalPrice());
            return bookingOrderItemView;
        }).toList();

        bookingOrderMerchantView.setBookingOrderViews(bookingOrderViews);
        bookingOrderMerchantView.setTransactionInfo(StringUtils.hasText(bookingOrderMerchant.getTransactionInfo()) ? applicationConfig.getBucketService() + "/" + bookingOrderMerchant.getTransactionInfo() : null);
        return bookingOrderMerchantView;
    }

    @Override
    public ResponseObject confirmBookingOrderMerchant(BookingOrderMerchantConfirmForm request) throws ResourceNotFound {
        BookingOrderMerchant bookingOrderMerchant = this.findById(request.getId());
        bookingOrderMerchant.setTransactionCode(request.getTransactionCode());
        bookingOrderMerchant.setStatus(PaymentStatus.SUCCESS.getValue());
        bookingOrderMerchant.setUpdatedAt(LocalDateTime.now());
        if (StringUtils.hasText(request.getTransactionInfo())) {
            String pathFile = this.transferFile(request.getTransactionInfo());
            bookingOrderMerchant.setTransactionInfo(pathFile);
            bookingOrderMerchant.setNameTransactionInfo(request.getNameTransactionInfo());
        }
        bookingOrderMerchantRepository.save(bookingOrderMerchant);
        return new ResponseObject(ErrorCode.SUCCESS.toString(), ErrorCode.SUCCESS.toString(), true);
    }

    private String transferFile(String url) {
        String cdn = applicationConfig.getCdnUrl();
        String bucketTmp = applicationConfig.getBucketTmp();
        String bucketService = applicationConfig.getBucketService();
        String datePath = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
        String path = "data_files/post_files/image/pay/" + datePath + "/" + url.substring(url.lastIndexOf("/") + 1);
        if (url.startsWith(cdn)) {
            sendFileTransferProducer.sendToQueue(
                    url.substring(cdn.length() + bucketTmp.length() + 1),
                    path,
                    bucketTmp,
                    bucketService
            );
        }
        return path;
    }

}
