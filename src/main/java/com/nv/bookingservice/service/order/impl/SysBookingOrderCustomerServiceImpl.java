package com.nv.bookingservice.service.order.impl;

import com.nv.bookingservice.api.view.order.BookingOrderCustomerPageView;
import com.nv.bookingservice.api.view.order.BookingOrderCustomerView;
import com.nv.bookingservice.infrastructure.config.ApplicationConfig;
import com.nv.bookingservice.infrastructure.constants.Message;
import com.nv.bookingservice.infrastructure.exception.ResourceNotFound;
import com.nv.bookingservice.model.document.BookingOrderCustomer;
import com.nv.bookingservice.repositories.nosql.BookingOrderCustomerRepository;
import com.nv.bookingservice.service.order.SysBookingOrderCustomerService;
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
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SysBookingOrderCustomerServiceImpl implements SysBookingOrderCustomerService {

    private final MongoTemplate mongoTemplate;

    private final ModelMapper modelMapper;

    private final BookingOrderCustomerRepository bookingOrderCustomerRepository;

    private final ApplicationConfig applicationConfig;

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
                            .regex(code, "i")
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
                        Sort.by(Sort.Direction.DESC, "created_at")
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
}