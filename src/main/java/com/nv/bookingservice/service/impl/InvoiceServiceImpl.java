package com.nv.bookingservice.service.impl;

import com.nv.bookingservice.api.forms.EnterOutputInvoiceForm;
import com.nv.bookingservice.infrastructure.constants.BookingOrderStatus;
import com.nv.bookingservice.infrastructure.constants.Constant;
import com.nv.bookingservice.infrastructure.constants.InvoiceStatus;
import com.nv.bookingservice.model.document.BookingOrderMerchant;
import com.nv.bookingservice.service.order.impl.SysBookingOrderCustomerServiceImpl;
import com.nv.bookingservice.api.view.InvoiceListView;
import com.nv.bookingservice.infrastructure.config.ApplicationConfig;
import com.nv.bookingservice.infrastructure.constants.ErrorCode;
import com.nv.bookingservice.infrastructure.exception.NVException;
import com.nv.bookingservice.model.document.BookingOrder;
import com.nv.bookingservice.model.document.Invoice;
import com.nv.bookingservice.repositories.nosql.BookingOrderRepository;
import com.nv.bookingservice.repositories.nosql.InvoiceRepository;
import com.nv.bookingservice.service.InvoiceService;
import com.nv.bookingservice.utils.SecurityUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class InvoiceServiceImpl implements InvoiceService {
    private final BookingOrderRepository bookingOrderRepository;
    private final InvoiceRepository invoiceRepository;
    private final ApplicationConfig applicationConfig;
    private final ModelMapper modelMapper;
    private final SysBookingOrderCustomerServiceImpl sysBookingOrderCustomerServiceImpl;
    private final MongoTemplate mongoTemplate;

    @Override
    public Page<InvoiceListView> invoiceList(Pageable pageable, Integer invoiceStatus) {
        Integer typeRole = SecurityUtils.getTypeRole();
        if (List.of(Constant.Account.ADMIN_INTERNAL_USER_SYSTEM, Constant.Account.ADMIN_INTERNAL_TOUR, Constant.Account.ACCOUNTANT_INTERNAL,
                Constant.Account.STAFF_INTERNAL).contains(typeRole)) {
            Page<Invoice> invoices = (invoiceStatus == null) ? invoiceRepository.findAll(pageable) : invoiceRepository.findByInvoiceStatus(invoiceStatus, pageable);
            Map<String, String> merchantNameMap = sysBookingOrderCustomerServiceImpl.getMerchantNameMap(new Query());
            return invoices.map(i -> {
                InvoiceListView view = new InvoiceListView();
                BookingOrder order = mongoTemplate.findOne(Query.query(Criteria.where("orderCode").is(i.getOrderCode())), BookingOrder.class);
                if (order != null) {
                    view.setPartnerName(merchantNameMap.get(order.getPartnerCode()));
                    if (order.getAttachFileUrls() != null && StringUtils.hasText(order.getInvoiceNumber())) {
                        String fullUrls = order.getAttachFileUrls().stream().map(url -> applicationConfig.getCdnUrl() + "/" + url).collect(Collectors.joining(","));
                        view.setOrderInfo(fullUrls);
                        view.setInputInvoiceNumber(order.getInvoiceNumber());
                    }
                    view.setTotalPrice(order.getTotalPrice());
                }
                if ( StringUtils.hasText(i.getOutputInvoiceFile()) && StringUtils.hasText(i.getOutputInvoiceNumber())) {
                    view.setOutputInvoiceFile(applicationConfig.getCdnUrl() + i.getOutputInvoiceFile());
                    view.setOutputInvoiceNumber(i.getOutputInvoiceNumber());
                }
                view.setId(i.getId());
                view.setOrderCode(i.getOrderCode());
                view.setInvoiceStatus(i.getInvoiceStatus());
                view.setUpdatedAt(i.getUpdatedAt());

                return view;
            });
        } else {
            throw new NVException(ErrorCode.SC_UNAUTHORIZED);
        }
    }

    @Override
    @Transactional
    public InvoiceListView enterOutPutInvoice(String id, EnterOutputInvoiceForm form) {
        Integer typeRole = SecurityUtils.getTypeRole();
        Invoice invoice = invoiceRepository.findById(id).orElseThrow(() -> new NVException(ErrorCode.INVOICE_NOT_FOUND));

        if (Objects.equals(typeRole, Constant.Account.ACCOUNTANT_INTERNAL)  ) {
            if (Objects.equals(invoice.getInvoiceStatus(), InvoiceStatus.OUTPUTED.getValue())) {
                throw new NVException(ErrorCode.INVOICE_ALREADY_OUTPUT);
            }


            if (!StringUtils.hasText(form.getFile()) || !StringUtils.hasText(form.getNumber())) {
                throw new NVException(ErrorCode.INVOICE_FILE_AND_NUMBER_REQUIRED);
            }

            if (invoiceRepository.existsByOutputInvoiceNumber(form.getNumber()) || bookingOrderRepository.existsByInvoiceNumber(form.getNumber())) {
                throw new NVException(ErrorCode.INVOICE_NUMBER_ALREADY_EXISTS);
            }

            invoice.setOutputInvoiceNumber(form.getNumber());
            invoice.setOutputInvoiceFile(form.getFile());
            invoice.setInvoiceStatus(InvoiceStatus.OUTPUTED.getValue());
            invoice.setUpdatedAt(LocalDateTime.now());

            BookingOrder bookingOrder = bookingOrderRepository.findByOrderCode(invoice.getOrderCode());
            if (bookingOrder == null) {
                throw new NVException(ErrorCode.BOOKING_NOT_FOUND);
            }
            bookingOrder.setOrderStatus(BookingOrderStatus.INVOICED.getValue());
            bookingOrder.setUpdatedAt(LocalDateTime.now());
            bookingOrderRepository.save(bookingOrder);

            invoiceRepository.save(invoice);
            return modelMapper.map(invoice, InvoiceListView.class);
        } else {
            throw new NVException(ErrorCode.SC_UNAUTHORIZED);
        }
    }

}
