package com.nv.bookingservice.service.order.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nv.bookingservice.api.forms.dto.CellDto;
import com.nv.bookingservice.api.forms.order.BookingOrderExportForm;
import com.nv.bookingservice.api.forms.order.BookingOrderFilterForm;
import com.nv.bookingservice.api.forms.order.BookingOrderMerchantConfirmForm;
import com.nv.bookingservice.api.forms.ticket.CreateBookingForm;
import com.nv.bookingservice.api.view.PageResponse;
import com.nv.bookingservice.api.view.ResponseObject;
import com.nv.bookingservice.api.view.order.*;
import com.nv.bookingservice.api.view.order.native_query.BookingOrderMerchantCountNativeQuery;
import com.nv.bookingservice.api.view.user.UserInfo;
import com.nv.bookingservice.api.view.user.UsersInfoView;
import com.nv.bookingservice.infrastructure.config.ApplicationConfig;
import com.nv.bookingservice.infrastructure.constants.*;
import com.nv.bookingservice.infrastructure.exception.NVException;
import com.nv.bookingservice.infrastructure.exception.ResourceNotFound;
import com.nv.bookingservice.infrastructure.proxy.UserProxy;
import com.nv.bookingservice.infrastructure.rabbitmq.producer.SendFileTransferProducer;
import com.nv.bookingservice.model.document.BookingOrder;
import com.nv.bookingservice.model.document.BookingOrderMerchant;
import com.nv.bookingservice.repositories.nosql.BookingOrderMerchantRepository;
import com.nv.bookingservice.repositories.nosql.BookingOrderRepository;
import com.nv.bookingservice.repositories.nosql.BookingRepositoryCustom;
import com.nv.bookingservice.service.order.SysBookingOrderMerchantService;
import com.nv.bookingservice.utils.SecurityUtils;
import com.nv.bookingservice.utils.StringUtilCustom;
import com.nv.bookingservice.utils.Utils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.dhatim.fastexcel.HyperLink;
import org.dhatim.fastexcel.Workbook;
import org.dhatim.fastexcel.Worksheet;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.springframework.data.domain.*;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.lang.reflect.Type;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.function.Function;
import java.util.function.UnaryOperator;
import java.util.stream.Collectors;

@Slf4j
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
    private final BookingRepositoryCustom bookingRepositoryCustom;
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

        bookingRepositoryCustom.findBookingOrderMerchant(query, code, transactionCode, startDate, endDate, status, null);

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
                    bookingOrderCustomerPageView.setTransactionInfo(StringUtils.hasText(  bookingOrderCustomer.getTransactionInfo()) ? applicationConfig.getCdnUrl() + "/" + applicationConfig.getBucketService() + "/" + bookingOrderCustomer.getTransactionInfo() : null);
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
        return getListMerchant(new ArrayList<>(uuidMerchant));
    }

    private Map<String, UsersInfoView> getListMerchant(List<String> uuidMerchant) {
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
    public BookingOrderMerchantView<BookingOrderItemView> detailBookingOrderMerchant(String id, Pageable pageable) throws ResourceNotFound {
        BookingOrderMerchant bookingOrderMerchant = this.findById(id);
        Type targetType = new TypeToken<BookingOrderMerchantView<BookingOrderItemView>>() {}.getType();
        BookingOrderMerchantView<BookingOrderItemView> bookingOrderMerchantView = modelMapper.map(bookingOrderMerchant, targetType);

        Page<BookingOrder> bookingOrders = bookingOrderRepository.findAllByOrderCodeIn(bookingOrderMerchant.getOrderCode(), pageable);
        Set<Long> userIds = bookingOrders.stream().map(BookingOrder::getUserId).collect(Collectors.toSet());
        List<UserInfo> userInfos = userProxy.getUserId(new ArrayList<>(userIds));
        Map<Long, UserInfo> userInfoMap = userInfos.stream().collect(Collectors.toMap(UserInfo::getId, Function.identity()));

        List<UsersInfoView> usersInfoViews = userProxy.getMerchantStructureUsersInfoView(List.of(bookingOrderMerchant.getPartnerCode()));
        if (usersInfoViews == null || usersInfoViews.isEmpty() || usersInfoViews.getFirst() == null) {
            return bookingOrderMerchantView;
        }
        UsersInfoView usersInfoView = usersInfoViews.getFirst();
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
            bookingOrderItemView.setNameMerchant(usersInfoView.getName());
            bookingOrderItemView.setTotalPrice(b.getTotalPrice());
            return bookingOrderItemView;
        }).toList();

        bookingOrderMerchantView.setBookingOrderViews(PageResponse.<BookingOrderItemView>builder()
                .content(bookingOrderViews)
                        .page(bookingOrders.getNumber())
                        .size(bookingOrders.getSize())
                        .totalElements(bookingOrders.getTotalElements())
                        .totalPages(bookingOrders.getTotalPages())
                .build());
        InfoMerchantBankView infoMerchantBankView = InfoMerchantBankView.builder()
                .branchBank(usersInfoView.getBranchBank())
                .nameBank(usersInfoView.getNameBank())
                .numberBank(usersInfoView.getNumberBank())
                .userNameBank(usersInfoView.getUserNameBank())
                .build();
        bookingOrderMerchantView.setTransactionInfo(StringUtils.hasText(bookingOrderMerchant.getTransactionInfo()) ? applicationConfig.getCdnUrl() + "/" + applicationConfig.getBucketService() + "/" + bookingOrderMerchant.getTransactionInfo() : null);
        bookingOrderMerchantView.setNameMerchant(usersInfoView.getName());
        bookingOrderMerchantView.setInfoMerchantBank(infoMerchantBankView);
        return bookingOrderMerchantView;
    }

    @Override
    public ResponseObject confirmBookingOrderMerchant(BookingOrderMerchantConfirmForm request) throws ResourceNotFound {
        BookingOrderMerchant bookingOrderMerchant = this.findById(request.getId());
        boolean exitedOrderMerchantWithTransactionCode = bookingOrderMerchantRepository.existsByOrderCode(request.getTransactionCode());
        if (exitedOrderMerchantWithTransactionCode) {
            throw new NVException("Mã giao dịch này đã tồn tại trên hệ thống. Vui lòng kiểm tra lại", true);
        }
        bookingOrderMerchant.setTransactionCode(request.getTransactionCode());
        bookingOrderMerchant.setStatus(PaymentStatus.SUCCESS.getValue());
        bookingOrderMerchant.setUpdatedAt(LocalDateTime.now());
        List<BookingOrder> bookingOrders = bookingOrderRepository.findAllByOrderCodeIn(bookingOrderMerchant.getOrderCode());
        if (StringUtils.hasText(request.getTransactionInfo())) {
            if (!ObjectUtils.isEmpty(bookingOrderMerchant.getTransactionInfo())) {
                throw new NVException("Đã cập nhật hóa đơn rồi", true);
            }
            StringUtilCustom.validateSizeFile(request.getTransactionInfo(), request.getSize());
            String pathFile = sendFileTransferProducer.transferFile(request.getTransactionInfo());
            bookingOrderMerchant.setTransactionInfo(pathFile);
            bookingOrderMerchant.setSize(request.getSize());
            bookingOrderMerchant.setNameTransactionInfo(request.getNameTransactionInfo());
            bookingOrders.forEach(b -> b.setBookingOrder(BookingOrderStatus.INVOICED.getValue()));
        }
        bookingOrderMerchantRepository.save(bookingOrderMerchant);
        bookingOrderRepository.saveAll(bookingOrders);
        return new ResponseObject(true, null, ErrorCode.SUCCESS.toString(), ErrorCode.SUCCESS.toString(), null, "true");
    }

    @Override
    public ResponseEntity<byte[]> exportExcel(BookingOrderExportForm request) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Integer typeRole = SecurityUtils.getTypeRole();
        boolean isAccountantInternal = Constant.Account.ACCOUNTANT_INTERNAL.equals(typeRole);

        if (!isAccountantInternal) {
            throw new NVException(ErrorCode.PERMISSION_DENIED);
        }
        String fileName = "Danh_sach_thanh_toan_nha_ban_" + LocalDateTime.now().getSecond();
        String dateSuffix = LocalDate.now().format(DateTimeFormatter.ofPattern("ddMMyy"));
        String encodedFilename = URLEncoder.encode(fileName.toUpperCase(Locale.ROOT) + dateSuffix + ".xlsx", StandardCharsets.UTF_8);

        try (Workbook workbook = new Workbook(out, "Booking Orders Merchant", "1.0")) {
            Worksheet sheet = workbook.newWorksheet(fileName);
            CellDto cellDto = CellDto.builder()
                    .title1("Mã yêu cầu").title2("Tổng đơn hàng").title3("Tổng thanh toán cho nhà bán").title4("Thông tin cho ngân hàng")
                    .title5("Mã giao dịch").title6("Thông tin giao dịch").title7("Thời gian cập nhật").title8("Trạng thái thanh toán").titleMerchant("Nhà cung cấp").build();
            Utils.writeHeader(sheet, 0, cellDto, false, false);
            int rowIndex = 1;
            // fill all
            Query query = new Query();
            if (ObjectUtils.isEmpty(request.getSelectedId()) && BookingOrderModeExcel.FILTER.name().equals(request.getMode())) {
                if (request.getFilters() != null) {
                    // find by filter
                    BookingOrderFilterForm form = request.getFilters();
                    bookingRepositoryCustom.findBookingOrderMerchant(query, ObjectUtils.isNotEmpty(form) && ObjectUtils.isNotEmpty(form.getCode()) ? form.getCode().getFirst() : null,
                            form.getTransactionCode(), form.getStartDate(), form.getEndDate(), null, null);
                }
            } else if (ObjectUtils.isNotEmpty(request.getSelectedId())){
               // find by selectedId
                query = new Query(Criteria.where("_id").in(request.getSelectedId()));
            }
            query.with(Sort.by(Sort.Direction.ASC, Constant.KeyAvailable.UPDATE_AT));
            List<BookingOrderMerchant> data = mongoTemplate.find(query, BookingOrderMerchant.class);
            Set<String> uuidMerchants = data.stream().map(BookingOrderMerchant::getPartnerCode).collect(Collectors.toSet());
            Map<String, UsersInfoView> mapMerchant = getListMerchant(new ArrayList<>(uuidMerchants));
            for (BookingOrderMerchant item : data) {
                int col = 0;
                sheet.value(rowIndex, col++, item.getCode()); // Mã yêu cầu
                sheet.value(rowIndex, col++, item.getTotalPrice()); // Tổng đơn hàng
                sheet.value(rowIndex, col++, item.getTotalPriceMerchant()); // Tổng thanh toán nhà bán

                // Các thông tin khác xử lý tùy theo logic Business của bạn
                UsersInfoView merchant = mapMerchant.get(item.getPartnerCode());
                if (merchant != null) {
                    sheet.style(rowIndex, col++).wrapText(true)
                            .verticalAlignment("top").set();
                    String bankInfo = formatBankInfo(merchant);
                    sheet.value(rowIndex, col, bankInfo);  // Thông tin ngân hàng
                    sheet.value(rowIndex, col++, merchant.getName()); // Nhà cung cấp
                }
                sheet.value(rowIndex, col++, item.getTransactionCode());  // Mã giao dịch
                if (StringUtils.hasText(item.getTransactionInfo())) {
                    // col++ để ghi vào cột "Thông tin giao dịch"
                    String fileNameTransaction = item.getTransactionInfo().substring(item.getTransactionInfo().lastIndexOf("/") + 1);
                    String name = fileNameTransaction.substring(0, fileNameTransaction.lastIndexOf("."));
                    sheet.value(rowIndex, col++, name);
                    sheet.style(rowIndex, col)
                            .fontColor("0000FF")
                            .underlined()
                            .set();
                    HyperLink link = new HyperLink(applicationConfig.getCdnUrl() + "/" + applicationConfig.getBucketService() + "/" + item.getTransactionInfo());
                    sheet.hyperlink(rowIndex, col, link);
                } else {
                    sheet.value(rowIndex, col++, "");
                }
                sheet.value(rowIndex, col++, item.getUpdatedAt().format(DateTimeFormatter.ofPattern(Constant.KeyAvailable.YYYY_MM_DD_HH_MM_SS)));  // Thời gian cập nhật
                sheet.value(rowIndex, col, PaymentStatus.fromValue(item.getStatus()).getVietnamese());  // Trạng thái thanh toán

                rowIndex++;
            }
        } catch (IOException e) {
            log.error(e.getMessage());
            throw new NVException(ErrorCode.SYSTEM_ERROR);
        }

        HttpHeaders headers = new HttpHeaders();
        headers.add(HttpHeaders.CONTENT_TYPE, "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        headers.setContentDispositionFormData("inline", encodedFilename);
        return ResponseEntity
                .ok()
                .headers(headers)
                .body(out.toByteArray());
    }

    private String formatBankInfo(UsersInfoView item) {
        UnaryOperator<String> s = val -> StringUtils.hasText(val) ? val : "";

        return String.format(
                "Số TK: %s%nNgân hàng: %s%nChi nhánh: %s%nChủ TK: %s",
                s.apply(item.getNumberBank()),
                s.apply(item.getNameBank()),
                s.apply(item.getBranchBank()),
                s.apply(item.getUserNameBank())
        );
    }

    @Override
    public ResponseEntity<byte[]> exportInDetail(String id) throws ResourceNotFound {
        BookingOrderMerchant bookingOrderMerchant = this.findById(id);
        List<BookingOrder> bookingOrders = bookingOrderRepository.findAllByOrderCodeIn(bookingOrderMerchant.getOrderCode());
        String uuidMerchant = bookingOrderMerchant.getPartnerCode();
        List<UsersInfoView> users = userProxy.getMerchantStructureUsersInfoView(Collections.singletonList(uuidMerchant));
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Integer typeRole = SecurityUtils.getTypeRole();
        boolean isAccountantInternal = Constant.Account.ACCOUNTANT_INTERNAL.equals(typeRole);
        boolean isAdminInterNalTour = Constant.Account.ADMIN_INTERNAL_TOUR.equals(typeRole);
        if (Boolean.TRUE.equals(isAccountantInternal) || Boolean.TRUE.equals(isAdminInterNalTour)) {
            String fileName = "Danh_sach_don_hang_da_thanh_toan_nha_ban_" + LocalDateTime.now().getSecond();
            String dateSuffix = LocalDate.now().format(DateTimeFormatter.ofPattern("ddMMyy"));
            String encodedFilename = URLEncoder.encode(fileName + dateSuffix + ".xlsx", StandardCharsets.UTF_8);

            try (Workbook workbook = new Workbook(out, "Booking Orders Merchant", "1.0")) {
                Worksheet sheet = workbook.newWorksheet(fileName);
                DecimalFormat df = new DecimalFormat("#,###");
                CellDto cellDto = CellDto.builder()
                        .title1("Mã yêu cầu").title2("Người đặt hàng").title3("Thời gian đặt").title4("Loại dịch vụ")
                        .title5("Nhà cung cấp").title6("Tống tiền").build();
                UsersInfoView usersInfoView = users.getFirst();
                Map<String, String> details = new LinkedHashMap<>();
                details.put("Mã yêu cầu:", bookingOrderMerchant.getCode());
                details.put("Tổng đơn hàng:", df.format(bookingOrderMerchant.getTotalPrice()));
                details.put("Tổng thanh toán cho nhà bán:", df.format(bookingOrderMerchant.getTotalPriceMerchant()));
                details.put("Số tài khoản:", usersInfoView.getNumberBank());
                details.put("Tên ngân hàng:", usersInfoView.getNameBank());
                details.put("Chi nhánh:", usersInfoView.getBranchBank());
                details.put("Tên chủ tài khoản:", usersInfoView.getUserNameBank());
                details.put("Nhà cung cấp:", usersInfoView.getName());
                details.put("Mã giao dịch:", bookingOrderMerchant.getTransactionCode());
                details.put("Thông tin giao dịch:", bookingOrderMerchant.getTransactionInfo());
                details.put("Thời gian cập nhật:", bookingOrderMerchant.getUpdatedAt().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
                details.put("Trạng thái thanh toán:", PaymentStatus.fromValue(bookingOrderMerchant.getStatus()).getVietnamese());

                sheet.range(0, 0, 0, 5).merge();
                sheet.style(0, 0).horizontalAlignment("center").verticalAlignment("center")
                        .set();
                sheet.value(0, 0, "TIÊU ĐỀ DANH SÁCH CHI TIẾT");
                sheet.width(1, 50);

                int rowIndex = 1;
                int currentStep = 0;
                for (Map.Entry<String, String> entry : details.entrySet()) {
                    int currentRow = rowIndex + currentStep;
                    sheet.style(currentRow, 0)
                            .horizontalAlignment("left")
                            .verticalAlignment("center")
                            .set();
                    sheet.value(currentRow, 0, entry.getKey());
                    var valueStyle = sheet.style(currentRow, 1)
                            .horizontalAlignment("left")
                            .verticalAlignment("center");

                    if (entry.getKey().contains("Tổng") || entry.getKey().contains("Mã yêu cầu")) {
                        valueStyle.bold();
                    }
                    if (entry.getKey().contains("Thông tin giao dịch") && StringUtils.hasText(entry.getValue())) {
                        String file = entry.getValue().substring(entry.getValue().lastIndexOf("/") + 1);
                        String displayName = file.contains(".") ? file.substring(0, file.lastIndexOf(".")) : "Xem tài liệu";

                        sheet.value(currentRow, 1, displayName);
                        valueStyle.fontColor("0000FF").underlined().set();

                        String fullUrl = applicationConfig.getCdnUrl() + "/" + applicationConfig.getBucketService() + "/" + entry.getValue();
                        sheet.hyperlink(currentRow, 1, new HyperLink(fullUrl, displayName));
                    } else if (entry.getKey().contains("Trạng thái")) {
                        if (entry.getValue().contains(PaymentStatus.PENDING.getVietnamese())) {
                            valueStyle.fontColor("FF9900");
                        } else {
                            valueStyle.fontColor("008000");
                        }
                        valueStyle.set();
                        sheet.value(currentRow, 1, "● " + entry.getValue());
                    } else {
                        valueStyle.set();
                        sheet.value(currentRow, 1, entry.getValue());
                    }
                    currentStep++;
                }

                rowIndex += details.size() + 1;
                Utils.writeHeader(sheet, rowIndex, cellDto, false, true);
                rowIndex++;
                Set<Long> userIds = bookingOrders.stream().map(BookingOrder::getUserId).collect(Collectors.toSet());
                Set<String> uuidMerchants = bookingOrders.stream().map(BookingOrder::getPartnerCode).collect(Collectors.toSet());
                List<UserInfo> userInfos = userProxy.getUserId(new ArrayList<>(userIds));
                Map<Long, UserInfo> userInfoMap = userInfos.stream().collect(Collectors.toMap(UserInfo::getId, Function.identity()));
                Map<String, UsersInfoView> mapMerchant = getListMerchant(new ArrayList<>(uuidMerchants));
                for (BookingOrder item : bookingOrders) {
                    int col = 0;
                    UserInfo userInfo = userInfoMap.get(item.getUserId());
                    sheet.value(rowIndex, col++, bookingOrderMerchant.getCode()); // Mã yêu cầu
                    sheet.value(rowIndex, col++, userInfo.getFullname()); // Người đặt hàng
                    sheet.value(rowIndex, col++, item.getCreatedAt()
                            .format(DateTimeFormatter.ofPattern(Constant.KeyAvailable.YYYY_MM_DD_HH_MM))); // Thời gian đặt hàng
                    List<CreateBookingForm.Order> orders = objectMapper.convertValue(item.getMoreInfo().get(Constant.KeyAvailable.ORDERS), new TypeReference<>() {
                    });
                    sheet.value(rowIndex, col++, !orders.isEmpty() && orders.getFirst().getProductType() != null ? orders.getFirst().getProductType().getName() : ""); // Loại dịch vụ
                    UsersInfoView merchant = mapMerchant.get(item.getPartnerCode());
                    sheet.value(rowIndex, col++, merchant.getName()); // Nhà cung cấp
                    sheet.value(rowIndex, col, df.format(item.getTotalPrice())); // Tổng tiền
                    rowIndex++;
                }

            } catch (IOException e) {
                log.error("Xuất file thất bại. Vui lòng thử lại" + e.getMessage());
            }
            HttpHeaders headers = new HttpHeaders();
            headers.add(HttpHeaders.CONTENT_TYPE, "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            headers.setContentDispositionFormData("inline", encodedFilename);
            return ResponseEntity
                    .ok()
                    .headers(headers)
                    .body(out.toByteArray());
        } else {
            throw new NVException(ErrorCode.PERMISSION_DENIED);
        }

    }


}
