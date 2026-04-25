package com.nv.bookingservice.service.order.impl;

import com.nv.bookingservice.api.forms.order.BookingOrderMerchantConfirmForm;
import com.nv.bookingservice.api.view.ResponseObject;
import com.nv.bookingservice.api.view.order.BookingOrderMerchantPageView;
import com.nv.bookingservice.api.view.order.BookingOrderMerchantView;
import com.nv.bookingservice.api.view.order.InfoMerchantBankView;
import com.nv.bookingservice.api.view.user.MerchantRes;
import com.nv.bookingservice.api.view.user.UsersInfoView;
import com.nv.bookingservice.infrastructure.config.ApplicationConfig;
import com.nv.bookingservice.infrastructure.constants.BookingOrderMerchantStatus;
import com.nv.bookingservice.infrastructure.constants.ErrorCode;
import com.nv.bookingservice.infrastructure.constants.Message;
import com.nv.bookingservice.infrastructure.exception.ResourceNotFound;
import com.nv.bookingservice.infrastructure.proxy.UserProxy;
import com.nv.bookingservice.infrastructure.rabbitmq.producer.SendFileTransferProducer;
import com.nv.bookingservice.model.document.BookingOrderMerchant;
import com.nv.bookingservice.repositories.nosql.BookingOrderMerchantRepository;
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

import java.time.LocalDateTime;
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

    public BookingOrderMerchant findById(String orderId) throws ResourceNotFound {
        return bookingOrderMerchantRepository.findById(orderId).orElseThrow(() -> new ResourceNotFound(Message.NOT_FOUND));
    }

    @Override
    public Page<BookingOrderMerchantPageView> searchBookingOrderMerchant(String code,
                                                                         String transactionCode,
                                                                         String updatedAt,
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

        if (StringUtils.hasText(updatedAt)) {
            LocalDateTime startUpdated = DateUtils.formatToStartOfDay(updatedAt);
            LocalDateTime endUpdated = DateUtils.formatToEndOfDay(updatedAt);
            query.addCriteria(
                    Criteria.where("updated_at")
                            .gte(startUpdated)
                            .lte(endUpdated)
            );
        }

        if (StringUtils.hasText(transactionCode)) {
            rootCriteria.add(
                    Criteria.where("transaction_code")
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
                        Sort.by(Sort.Direction.DESC, "updated_at")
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
        Set<String> uuidAccounts = data.stream().map(BookingOrderMerchant::getPartnerCode).collect(Collectors.toSet());
        List<MerchantRes> merchantRes = userProxy.getMerchantByUUid(new ArrayList<>(uuidAccounts));
        List<String> uuidAccount = merchantRes.stream().map(MerchantRes::getUuidAccount).toList();
        List<UsersInfoView> users = userProxy.getUsers(uuidAccount);
        if (users == null || users.isEmpty()) {
            return Collections.emptyMap();
        }
        return users.stream()
                .filter(u -> StringUtils.hasText(u.getUuid()))
                .collect(Collectors.toMap(
                        UsersInfoView::getUuid,
                        Function.identity(),
                        (u1, u2) -> u1   // nếu trùng key, lấy bản ghi đầu
                ));
    }

    @Override
    public BookingOrderMerchantView detailBookingOrderMerchant(String id) throws ResourceNotFound {
        BookingOrderMerchant bookingOrderMerchant = this.findById(id);
        BookingOrderMerchantView bookingOrderMerchantView = modelMapper.map(bookingOrderMerchant, BookingOrderMerchantView.class);
        bookingOrderMerchantView.setTransactionInfo(StringUtils.hasText(bookingOrderMerchant.getTransactionInfo()) ? applicationConfig.getBucketService() + "/" + bookingOrderMerchant.getTransactionInfo() : null);
        return bookingOrderMerchantView;
    }

    @Override
    public ResponseObject confirmBookingOrderMerchant(BookingOrderMerchantConfirmForm request) throws ResourceNotFound {
        BookingOrderMerchant bookingOrderMerchant = this.findById(request.getId());
        bookingOrderMerchant.setTransactionCode(request.getTransactionCode());
        bookingOrderMerchant.setStatus(BookingOrderMerchantStatus.PAYMENT.getValue());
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
        String bucketTmp = applicationConfig.getBucketTmp();
        String bucketService = applicationConfig.getBucketService();
        String path = "";
        if (url.startsWith(bucketTmp + "/")) {
            path = url.substring(bucketTmp.length() + 1);
            sendFileTransferProducer.sendToQueue(
                    path,
                    path,
                    bucketTmp,
                    bucketService
            );
        }
        return path;
    }

}
