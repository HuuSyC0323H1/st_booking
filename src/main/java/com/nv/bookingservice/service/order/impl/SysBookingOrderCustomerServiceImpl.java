package com.nv.bookingservice.service.order.impl;

import com.nv.bookingservice.api.forms.order.BookingOrderCustomerConfirmForm;
import com.nv.bookingservice.api.forms.order.BookingOrderCustomerUpdateForm;
import com.nv.bookingservice.api.view.ResponseObject;
import com.nv.bookingservice.api.view.order.BookingOrderCustomerPageView;
import com.nv.bookingservice.api.view.order.BookingOrderCustomerView;
import com.nv.bookingservice.infrastructure.config.ApplicationConfig;
import com.nv.bookingservice.infrastructure.constants.*;
import com.nv.bookingservice.infrastructure.exception.ResourceNotFound;
import com.nv.bookingservice.infrastructure.rabbitmq.producer.SendFileTransferProducer;
import com.nv.bookingservice.model.document.BookingOrder;
import com.nv.bookingservice.model.document.BookingOrderCustomer;
import com.nv.bookingservice.model.document.InfoCustomer;
import com.nv.bookingservice.repositories.nosql.BookingOrderCustomerRepository;
import com.nv.bookingservice.repositories.nosql.BookingOrderRepository;
import com.nv.bookingservice.service.order.SysBookingOrderCustomerService;
import com.nv.bookingservice.utils.DateUtils;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.*;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class SysBookingOrderCustomerServiceImpl implements SysBookingOrderCustomerService {

    private final MongoTemplate mongoTemplate;

    private final ModelMapper modelMapper;

    private final BookingOrderCustomerRepository bookingOrderCustomerRepository;

    private final ApplicationConfig applicationConfig;

    private final SendFileTransferProducer sendFileTransferProducer;

    private final BookingOrderRepository bookingOrderRepository;

    private final SysBookingOrderServiceImpl sysBookingOrderServiceImpl;



    public BookingOrderCustomer findById(String orderId) throws ResourceNotFound {
        return bookingOrderCustomerRepository.findById(orderId).orElseThrow(() -> new ResourceNotFound(Message.NOT_FOUND));
    }

    @Override
    public Page<BookingOrderCustomerPageView> searchBookingOrderCustomer(String code,
                                                                         String orderCode,
                                                                         String updatedAt,
                                                                         Integer status,
                                                                         Pageable pageable) {
        Query query = new Query();
        List<Criteria> rootCriteria = new ArrayList<>();

        if (StringUtils.hasText(code)) {
            rootCriteria.add(
                    Criteria.where("code")
                            .regex(code, "i")
            );
        }

        if (StringUtils.hasText(orderCode)) {
            rootCriteria.add(
                    Criteria.where("order_code")
                            .regex(orderCode, "i")
            );
        }

        if (status != null) {
            rootCriteria.add(
                    Criteria.where("status").is(status)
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
                        Sort.by(Sort.Direction.DESC, Constant.KeyAvailable.UPDATE_AT)
                )
        );
        List<BookingOrderCustomer> data = mongoTemplate.find(query, BookingOrderCustomer.class);
        long total = mongoTemplate.count(Query.of(query).limit(-1).skip(-1), BookingOrderCustomer.class);
        List<BookingOrderCustomerPageView> result = data.stream()
                .map(bookingOrderCustomer -> {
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
    public BookingOrderCustomerView detailBookingOrderCustomer(String id) throws ResourceNotFound {
        BookingOrderCustomer bookingOrderCustomer = this.findById(id);
        BookingOrderCustomerView bookingOrderCustomerView = new BookingOrderCustomerView();
        modelMapper.map(bookingOrderCustomer, bookingOrderCustomerView);
        bookingOrderCustomerView.setTransactionInfo(StringUtils.hasText(bookingOrderCustomer.getTransactionInfo()) ? applicationConfig.getBucketService() + "/" + bookingOrderCustomer.getTransactionInfo() : null);
        return bookingOrderCustomerView;
    }

    @Override
    @Transactional
    public ResponseObject confirmBookingOrderCustomer(BookingOrderCustomerConfirmForm request) throws ResourceNotFound {
        BookingOrderCustomer bookingOrderCustomer = this.findById(request.getId());
        bookingOrderCustomer.setTransactionCode(request.getTransactionCode());
        bookingOrderCustomer.setStatus(BookingOrderCustomerStatus.PAYMENT.getValue());
        bookingOrderCustomer.setUpdatedAt(LocalDateTime.now());
        if (StringUtils.hasText(request.getTransactionInfo())) {
            String pathFile = this.transferFile(bookingOrderCustomer.getTransactionInfo());
            if (StringUtils.hasText(pathFile)) {
                bookingOrderCustomer.setTransactionInfo(pathFile);
                bookingOrderCustomer.setNameTransactionInfo(request.getNameTransactionInfo());
            }
        }
        bookingOrderCustomerRepository.save(bookingOrderCustomer);
        String orderCodes = bookingOrderCustomer.getOrderCode();
        BookingOrder bookingOrders = bookingOrderRepository.findByOrderCode(orderCodes);
        if (bookingOrders != null) {
            bookingOrders.setPaymentStatus(PaymentStatus.REFUNDED.getValue());
            bookingOrderRepository.save(bookingOrders);
        }
        return new ResponseObject(ErrorCode.SUCCESS.toString(), ErrorCode.SUCCESS.toString(), true);
    }

    private String transferFile(String url) {
        String path = "";
        String bucketTmp = applicationConfig.getBucketTmp();
        String bucketService = applicationConfig.getBucketService();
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

    @Override
    public ResponseObject updateBookingOrderCustomer(BookingOrderCustomerUpdateForm request) throws ResourceNotFound {
        BookingOrderCustomer bookingOrderCustomer = this.findById(request.getId());
        InfoCustomer infoCustomer = new InfoCustomer();
        infoCustomer.setNameBank(request.getNameBank());
        infoCustomer.setBranchBank(request.getBranchBank());
        infoCustomer.setNumberBank(request.getNumberBank());
        infoCustomer.setUserNameBank(request.getUserNameBank());
        bookingOrderCustomer.setInfoCustomer(infoCustomer);
        bookingOrderCustomer.setStatus(BookingOrderCustomerStatus.WAIT_PAYMENT.getValue());
        bookingOrderCustomer.setUpdatedAt(LocalDateTime.now());
        bookingOrderCustomerRepository.save(bookingOrderCustomer);
        return new ResponseObject(ErrorCode.SUCCESS.toString(), ErrorCode.SUCCESS.toString(), true);
    }

    public Map<String, String> getMerchantNameMap(Query query) {
        List<BookingOrder> data = mongoTemplate.find(query, BookingOrder.class);
        return sysBookingOrderServiceImpl.getMerchantNameMap(data, TypeInfo.GET_NAME_MERCHANT.getValue());
    }

}