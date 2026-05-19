package com.nv.bookingservice.service.impl;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nv.bookingservice.api.forms.EnterOutputInvoiceForm;
import com.nv.bookingservice.api.forms.order.FileBookingOrderForm;
import com.nv.bookingservice.api.forms.ticket.BookingTicketMailInfo;
import com.nv.bookingservice.api.view.invoice.InvoiceCountView;
import com.nv.bookingservice.api.view.invoice.native_query.InvoiceCountNativeQuery;
import com.nv.bookingservice.infrastructure.constants.BookingOrderStatus;
import com.nv.bookingservice.infrastructure.constants.Constant;
import com.nv.bookingservice.infrastructure.constants.InvoiceStatus;
import com.nv.bookingservice.infrastructure.rabbitmq.producer.SendFileTransferProducer;
import com.nv.bookingservice.model.MailTemplate;
import com.nv.bookingservice.model.document.FileBookingOrder;
import com.nv.bookingservice.repositories.MailTemplateRepository;
import com.nv.bookingservice.service.MailService;
import com.nv.bookingservice.service.TicketBookingService;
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
import com.nv.bookingservice.utils.DateUtils;
import com.nv.bookingservice.utils.SecurityUtils;
import com.nv.bookingservice.utils.StringUtilCustom;
import com.nv.bookingservice.utils.Utils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.*;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.io.File;
import java.net.URI;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.ArrayList;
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
    private final MailTemplateRepository mailTemplateRepository;
    private final TicketBookingService ticketBookingService;
    private final ObjectMapper objectMapper;
    private final MailService mailService;
    private final SendFileTransferProducer sendFileTransferProducer;

    @Override
    public Page<InvoiceListView> invoiceList(Pageable pageable, Integer invoiceStatus, String outputNumber, String inputNumber, String orderCode, String startDate, String endDate) {
        Integer typeRole = SecurityUtils.getTypeRole();
        if (List.of(Constant.Account.ADMIN_INTERNAL_USER_SYSTEM, Constant.Account.ADMIN_INTERNAL_TOUR, Constant.Account.ACCOUNTANT_INTERNAL, Constant.Account.STAFF_INTERNAL).contains(typeRole)) {
            Query query = new Query();
            List<Criteria> rootCriteria = new ArrayList<>();

            if (StringUtils.hasText(orderCode)) {
                rootCriteria.add(
                        Criteria.where("order_code")
                                .regex(orderCode.trim(), "i")
                );
            }

            if (invoiceStatus != null) {
                rootCriteria.add(
                        Criteria.where("invoice_status").is(invoiceStatus)
                );
            }

            if (StringUtils.hasText(outputNumber)) {
                rootCriteria.add(
                        Criteria.where("output_invoice_number")
                                .regex(outputNumber.trim(), "i")
                );
            }

            if (StringUtils.hasText(inputNumber)) {
                rootCriteria.add(
                        Criteria.where("input_invoice_number")
                                .regex(inputNumber.trim(), "i")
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

            List<Invoice> data = mongoTemplate.find(query, Invoice.class);
            long total = mongoTemplate.count(Query.of(query).limit(-1).skip(-1), Invoice.class);
            Map<String, String> merchantNameMap = sysBookingOrderCustomerServiceImpl.getMerchantNameMap(new Query());

            List<InvoiceListView> result = data.stream()
                    .map(invoice -> {
                        InvoiceListView invoiceListView = new InvoiceListView();
                        modelMapper.map(invoice, invoiceListView);
                        BookingOrder order = mongoTemplate.findOne(Query.query(Criteria.where("orderCode").is(invoice.getOrderCode())), BookingOrder.class);

                        if (order != null) {
                            invoiceListView.setPartnerName(merchantNameMap.get(order.getPartnerCode()));
                            if (order.getAttachFileUrls() != null && StringUtils.hasText(order.getInvoiceNumber())) {
                                String fullUrls = order.getAttachFileUrls().stream().map(url -> applicationConfig.getCdnUrl() + "/" + url).collect(Collectors.joining(","));
                                invoiceListView.setOrderInfo(fullUrls);
                                invoiceListView.setInputInvoiceNumber(invoice.getInputInvoiceNumber());
                            }
                            invoiceListView.setTotalPrice(order.getTotalPrice());
                        }
                        if (StringUtils.hasText(invoice.getOutputInvoiceFile()) && StringUtils.hasText(invoice.getOutputInvoiceNumber())) {
                            String path = Paths.get(applicationConfig.getBucketService(), invoice.getOutputInvoiceFile())
                                    .toString()
                                    .replace(File.separator, "/");
                            invoiceListView.setOutputInvoiceFile(applicationConfig.getCdnUrl() + "/" + path);
                            invoiceListView.setOutputInvoiceNumber(invoice.getOutputInvoiceNumber());
                        }
                        invoiceListView.setId(invoice.getId());

                        invoiceListView.setOrderCode(invoice.getOrderCode());
                        invoiceListView.setInvoiceStatus(invoice.getInvoiceStatus());
                        invoiceListView.setCreateAt(invoice.getCreatedAt());
                        invoiceListView.setUpdatedAt(invoice.getUpdatedAt());
                        return invoiceListView;
                    })
                    .toList();
            return new PageImpl<>(result, pageable, total);
        } else {
            throw new NVException(ErrorCode.SC_UNAUTHORIZED);
        }
    }

    @Override
    @Transactional
    public InvoiceListView enterOutPutInvoice( EnterOutputInvoiceForm form) {
        LocalDateTime now = LocalDateTime.now();
        Integer typeRole = SecurityUtils.getTypeRole();
        Invoice invoice = invoiceRepository.findById(form.getId()).orElseThrow(() -> new NVException(ErrorCode.INVOICE_NOT_FOUND));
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

            if (form.getNumber().trim().length() !=8){
                throw new NVException(ErrorCode.NOT_ENOUGH_CHARACTERS);
            }

            if (form.getNumber().trim().matches("0+")){
                throw new NVException(ErrorCode.DO_NOT_ALLOWS_ALL_ZEROS);
            }

            if (form.getNumber().trim().matches(".*\\s.*")){
                throw new NVException(ErrorCode.MUST_NOT_CONTAIN_WHITE_SPACES);

            }

            if (!form.getNumber().trim().matches("[0-9]+")){
                throw new NVException(ErrorCode.ONLY_ALLOW_NUMBERS_FROM_0_TO_9);
            }
            StringUtilCustom.validateSizeFile(form.getFile(), form.getSize());

            String file = this.transferPathFile(form.getFile());
            invoice.setOutputInvoiceNumber(form.getNumber().trim());
            invoice.setOutputInvoiceFile(file);
            invoice.setSize(form.getSize());
            invoice.setInvoiceStatus(InvoiceStatus.OUTPUTED.getValue());
            invoice.setUpdatedAt(now);

            BookingOrder bookingOrder = bookingOrderRepository.findByOrderCode(invoice.getOrderCode());
            if (bookingOrder == null) {
                throw new NVException(ErrorCode.BOOKING_NOT_FOUND);
            }
            bookingOrder.setOrderStatus(BookingOrderStatus.INVOICED.getValue());
            bookingOrder.setUpdatedAt(now);
            bookingOrder.setExportInvoiceDate(now);
            bookingOrderRepository.save(bookingOrder);

            invoiceRepository.save(invoice);

            MailTemplate mailTemplate = mailTemplateRepository.findByCode("EXPORT_INFO");
            BookingTicketMailInfo bookingTicketMailInfo = ticketBookingService.buildEmailProduct(bookingOrder,
                    objectMapper.convertValue(bookingOrder.getMoreInfo().get(Constant.KeyAvailable.ORDERS), new TypeReference<>() {
                    }),
                    false);
            bookingTicketMailInfo.setPaymentStatus(Integer.valueOf(BookingOrderStatus.EXPORT_TICKET.getValue()));
            mailService.sendMailPaymentOrder(mailTemplate, bookingTicketMailInfo);
            return modelMapper.map(invoice, InvoiceListView.class);
        } else {
            throw new NVException(ErrorCode.SC_UNAUTHORIZED);
        }
    }

    private String transferPathFile(String url) {
        String bucketTmp = applicationConfig.getBucketTmp();
        String bucketService = applicationConfig.getBucketService();
        URI uri = URI.create(url);
        url = uri.getPath();
        if (url.startsWith("/")) {
            url = url.substring(1);
        }
        if (StringUtils.hasText(url) && url.startsWith(bucketTmp + "/")) {
            String path = url.substring(bucketTmp.length() + 1);
            sendFileTransferProducer.sendToQueue(path, path, bucketTmp, bucketService);
            url = path;
        } else if (url.startsWith(bucketService + "/")) {
            url = Utils.deletePrefixImagesOrVideo(url);
            log.info("vào trong service");
        }
        return url;
    }


}
