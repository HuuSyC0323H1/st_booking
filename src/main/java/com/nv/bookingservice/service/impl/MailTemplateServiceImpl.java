package com.nv.bookingservice.service.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.BaseFont;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import com.itextpdf.text.pdf.draw.LineSeparator;
import com.nv.bookingservice.api.forms.ticket.BookingTicketMailInfo;
import com.nv.bookingservice.api.forms.ticket.CreateBookingForm;
import com.nv.bookingservice.api.view.product.PackageSurchargeView;
import com.nv.bookingservice.api.view.user.UserInfo;
import com.nv.bookingservice.infrastructure.config.ApplicationConfig;
import com.nv.bookingservice.infrastructure.constants.BookingOrderStatus;
import com.nv.bookingservice.infrastructure.constants.Constant;
import com.nv.bookingservice.infrastructure.constants.PaymentStatus;
import com.nv.bookingservice.infrastructure.proxy.FileProxy;
import com.nv.bookingservice.infrastructure.proxy.UserProxy;
import com.nv.bookingservice.model.document.BookingOrder;
import com.nv.bookingservice.model.document.PaymentLog;
import com.nv.bookingservice.model.product.Product;
import com.nv.bookingservice.model.product.ProductGroupPackageSchedule;
import com.nv.bookingservice.model.product.ProductPackageInfoSchedule;
import com.nv.bookingservice.model.product.ProductPolicies;
import com.nv.bookingservice.repositories.PaymentLogRepository;
import com.nv.bookingservice.repositories.nosql.BookingOrderRepository;
import com.nv.bookingservice.repositories.product.ProductGroupPackageScheduleRepository;
import com.nv.bookingservice.repositories.product.ProductRepository;
import com.nv.bookingservice.service.MailTemplateService;
import com.nv.bookingservice.utils.RoundedBorder;
import com.nv.bookingservice.utils.Timeline;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.jsoup.Jsoup;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class MailTemplateServiceImpl implements MailTemplateService {

    private final ObjectMapper objectMapper;
    private final ApplicationConfig applicationConfig;
    private final UserProxy userProxy;
    private final FileProxy fileProxy;
    private final PaymentLogRepository paymentLogRepository;
    private final ProductRepository productRepository;
    private final BookingOrderRepository bookingOrderRepository;
    private final ProductGroupPackageScheduleRepository productGroupPackageScheduleRepository;

    private static final DecimalFormat df = new DecimalFormat("#,###");
    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss");
    private static final DateTimeFormatter formatter2 = DateTimeFormatter.ofPattern("HH:mm dd/MM/yyyy");

    @Override
    public BookingTicketMailInfo buildEmailProduct(BookingOrder bookingOrder, List<CreateBookingForm.Order> orderList, Boolean createFile) {
        BookingTicketMailInfo mailInfo = new BookingTicketMailInfo();
        CreateBookingForm.Customer customer = objectMapper.convertValue(bookingOrder.getMoreInfo().get(Constant.KeyAvailable.CUSTOMER_KEY), CreateBookingForm.Customer.class);
        List<CreateBookingForm.Coupon> coupons = objectMapper.convertValue(bookingOrder.getMoreInfo().get(Constant.KeyAvailable.COUPONS), new TypeReference<>() {});
        CreateBookingForm.CancelInfo cancelInfo = objectMapper.convertValue(bookingOrder.getMoreInfo().get("cancel_info"), CreateBookingForm.CancelInfo.class);
        mailInfo.setOrderCode(bookingOrder.getOrderCode());
        mailInfo.setEmail(customer.getEmail());
        mailInfo.setPhone(customer.getPhone());
        mailInfo.setFullName(customer.getFirstName() + " " + customer.getLastName());

        LocalDate date = LocalDate.parse(orderList.getFirst().getCheckInDate(),
                DateTimeFormatter.ofPattern(Constant.KeyAvailable.YYYY_MM_DD));
        String checkInDate = date.format(DateTimeFormatter.ofPattern(Constant.KeyAvailable.DD_MM_YYYY));
        mailInfo.setCheckInDate(checkInDate);

        String formattedPrice = df.format(bookingOrder.getPaymentAmount()).replace(",", ".");

        mailInfo.setTotalPrice(formattedPrice);
        PaymentLog paymentLog = paymentLogRepository.findByOrders(bookingOrder.getOrderCode());
        PaymentStatus status = PaymentStatus.fromValue(paymentLog.getStatus());
        mailInfo.setStatus(BookingOrderStatus.fromValue(bookingOrder.getOrderStatus()).getVietnamese());
        mailInfo.setPaymentStatus(status.getValue());

        String createdAtStr = bookingOrder.getCreatedAt().format(formatter);
        mailInfo.setCreatedAt(createdAtStr);

        String paymentDeadLine = bookingOrder.getCreatedAt().plusMinutes(30).format(formatter2);
        mailInfo.setPaymentDeadline(paymentDeadLine);
        mailInfo.setPaymentTime(paymentLog.getPaymentDate() != null ? paymentLog.getPaymentDate().format(formatter) : "");
        mailInfo.setBookingOrder(bookingOrder.getBookingOrder());
        mailInfo.setServiceStatus(bookingOrder.getServiceStatus());

        List<BookingTicketMailInfo.ItemOrder> itemOrders = new ArrayList<>();
        orderList.forEach(order -> {
            BookingTicketMailInfo.ItemOrder itemOrder = new BookingTicketMailInfo.ItemOrder();

            itemOrder.setProductId(order.getProductId());
            itemOrder.setProductName(order.getProductName());
            itemOrder.setProductThumbnail(applicationConfig.getCdnUrl() + order.getThumbnail());
            itemOrder.setProductTypeCode(order.getProductType().getCode());
            itemOrder.setProductTypeName(order.getProductType().getName());
            itemOrder.setProductPackageName(order.getPackageName());

            List<String> surcharges = order.getSurcharges().stream().map(PackageSurchargeView.SurchargeChildView::getName).toList();
            itemOrder.setSurcharges(surcharges);

            List<BookingTicketMailInfo.QuantilyObject> objects = order.getTickets().stream().map(ticket -> {
                BookingTicketMailInfo.QuantilyObject quantilyObject = new BookingTicketMailInfo.QuantilyObject();
                quantilyObject.setObjectName(ticket.getClassify());
                quantilyObject.setQuantity(String.valueOf(ticket.getQuantity()));
                return quantilyObject;
            }).toList();
            itemOrder.setObjects(objects);
            itemOrders.add(itemOrder);
        });
        if (ObjectUtils.isNotEmpty(coupons)) {
            mailInfo.setDiscountAmount(bookingOrder.getTotalPrice().subtract(bookingOrder.getPaymentAmount()).toPlainString());
            mailInfo.setSavingAmount(bookingOrder.getTotalPrice().subtract(bookingOrder.getPaymentAmount()).toPlainString());
        }

        if (cancelInfo != null) {
            LocalDateTime dateRequestTime = LocalDateTime.parse(String.valueOf(cancelInfo.getRequestDate()));
            String requestTime = dateRequestTime.format(DateTimeFormatter.ofPattern(Constant.KeyAvailable.DD_MM_YYYY));
            mailInfo.setRequestTime(requestTime);
            mailInfo.setReason(cancelInfo.getReason());
            if ("CUSTOMER".equals(cancelInfo.getType())) {
                List<Long> ids = Optional.ofNullable(cancelInfo.getIdUserRequest())
                    .map(Long::valueOf).map(List::of)
                    .orElse(List.of());
                List<UserInfo> usersInfoViews = userProxy.getUserId(ids);
                mailInfo.setRequester(usersInfoViews.getFirst().getFullname());
            } else {
                mailInfo.setRequester("Sentrip");
            }
        }
        mailInfo.setItems(itemOrders);
        mailInfo.setMailReceiver(customer.getEmail());
        mailInfo.setAdvertises(new ArrayList<>());
        List<String> advertises = checkAttachedFiles(bookingOrder, mailInfo, orderList, createFile);
        mailInfo.setAttachedFiles(advertises);
        return mailInfo;
    }

    private List<String> checkAttachedFiles(BookingOrder bookingOrder, BookingTicketMailInfo mailInfo, List<CreateBookingForm.Order> orderList, Boolean createFile) {
        List<String> advertises = new ArrayList<>();
        if (Boolean.TRUE.equals(createFile)) {
            List<ProductGroupPackageSchedule> groupPackageSchedules = null;
            Set<Long> packageIds = orderList.stream().map(CreateBookingForm.Order::getPackageId).collect(Collectors.toSet());
            if (!List.of(Constant.ProductType.TICKET, Constant.ProductType.SPA).contains(orderList.getFirst().getProductType().getCode())) {
                groupPackageSchedules = productGroupPackageScheduleRepository.findProductGroupPackageScheduleByIdIn(new ArrayList<>(packageIds));
            }
            Boolean requestInvoice = objectMapper.convertValue(bookingOrder.getMoreInfo().get("requestInvoice"), Boolean.class);
            CreateBookingForm.Invoice invoice = objectMapper.convertValue(bookingOrder.getMoreInfo().get("invoice"), CreateBookingForm.Invoice.class);
            createPdfBookingOrder(bookingOrder, orderList, mailInfo, advertises, groupPackageSchedules, Boolean.TRUE.equals(requestInvoice) ? invoice : null);
        } else {
            if (bookingOrder.getOrderStatus().equals(BookingOrderStatus.CONFIRM.getValue()) && Objects.equals(bookingOrder.getPaymentStatus(), PaymentStatus.SUCCESS.getValue()) && bookingOrder.getFiles().isEmpty()) {
                advertises.addAll(bookingOrder.getAttachFileUrls().stream()
                        .map(url -> applicationConfig.getCdnUrl() + url)
                        .toList());
            } else if (bookingOrder.getOrderStatus().equals(BookingOrderStatus.WAIT_EXPORT_INVOICED.getValue()) && Objects.equals(bookingOrder.getPaymentStatus(), PaymentStatus.SUCCESS.getValue()) && !bookingOrder.getFiles().isEmpty()) {
                advertises.addAll(bookingOrder.getFiles().stream().map(f -> applicationConfig.getCdnUrl() + "/service/" + f.getUrl()).toList());
            }
        }
        return advertises;
    }

    @Override
    public void createPdfBookingOrder(BookingOrder bookingOrder, List<CreateBookingForm.Order> orderList, BookingTicketMailInfo mailInfo, List<String> attachFileUrls, List<ProductGroupPackageSchedule> groupPackageSchedules, CreateBookingForm.Invoice invoice) {
        try {
            // Cài đặt Font và Màu sắc
            BaseFont baseFontBold = BaseFont.createFont("/static/Inter-Bold.otf", BaseFont.IDENTITY_H, BaseFont.EMBEDDED, true);
            BaseFont baseFont = BaseFont.createFont("/static/Inter-Medium.otf", BaseFont.IDENTITY_H, BaseFont.EMBEDDED, true);

            Font fontNormal10 = new Font(baseFont, 10, Font.NORMAL);
            Font fontNormal12 = new Font(baseFont, 12, Font.NORMAL);
            Font fontBold = new Font(baseFontBold, 10, Font.NORMAL);
            Font fontBold12 = new Font(baseFontBold, 12, Font.NORMAL);

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            Document document = new Document(PageSize.A4, 24, 24, 0, 24);

            PdfWriter writer = PdfWriter.getInstance(document, out);
            BaseColor blueSentrip = new BaseColor(43, 71, 153);
            writer.setPageEvent(new HeaderEvent(blueSentrip));
            document.open(); // Document is opened here

            // PHẦN NỀN XANH & LOGO ---
            PdfPTable logoTable = new PdfPTable(1);
            logoTable.setTotalWidth(PageSize.A4.getWidth());
            logoTable.setLockedWidth(true);

            PdfPCell logoCell = new PdfPCell();
            logoCell.setBorder(Rectangle.NO_BORDER);
            logoCell.setBackgroundColor(blueSentrip);
            logoCell.setPaddingLeft(19f);
            logoCell.setPaddingBottom(9f);
            logoCell.setPaddingTop(9f);

            logoTable.addCell(logoCell);
            logoTable.writeSelectedRows(0, -1, 0, PageSize.A4.getHeight(), writer.getDirectContent());

            InputStream logoStream = getClass().getResourceAsStream("/static/Logo.png");
            if (logoStream != null) {
                Image logoImg = Image.getInstance(logoStream.readAllBytes());
                logoImg.setInterpolation(true);
                logoImg.scaleToFit(80, 42); // Chỉnh kích thước logo
                logoCell.addElement(logoImg);
            }

            logoTable.addCell(logoCell);
            logoTable.setSpacingAfter(12f);
            document.add(logoTable);

            // --- 3. TIÊU ĐỀ & MÃ ĐƠN HÀNG (Dưới thanh xanh) ---
            PdfPTable titleTable = new PdfPTable(2);
            titleTable.setWidthPercentage(100);
            titleTable.setWidths(new float[]{60, 40});

            PdfPCell cellTitle = new PdfPCell(new Phrase(orderList.getFirst().getProductName(), new Font(baseFont, 16, Font.NORMAL)));
            cellTitle.setBorder(Rectangle.NO_BORDER);
            cellTitle.setVerticalAlignment(Element.ALIGN_BOTTOM);
            titleTable.addCell(cellTitle);

            // Mã đơn hàng với số màu xanh
            Phrase codePhrase = new Phrase();
            codePhrase.add(new Chunk("Mã đơn hàng: ", fontNormal10));
            codePhrase.add(new Chunk(bookingOrder.getOrderCode(), new Font(baseFont, 12, Font.NORMAL, blueSentrip)));

            PdfPCell cellCode = new PdfPCell(codePhrase);
            cellCode.setHorizontalAlignment(Element.ALIGN_RIGHT);
            cellCode.setVerticalAlignment(Element.ALIGN_BOTTOM);
            cellCode.setBorder(Rectangle.NO_BORDER);
            titleTable.addCell(cellCode);

            document.add(titleTable);

            LineSeparator ls = new LineSeparator(0.5f, 100, BaseColor.LIGHT_GRAY, Element.ALIGN_CENTER, 5);
            Paragraph lineParagraph = new Paragraph();
            lineParagraph.add(new Chunk(ls));
            lineParagraph.setSpacingAfter(2f);
            document.add(lineParagraph);

            for (CreateBookingForm.Order order : orderList) {
                // --- GÓI DỊCH VỤ ---
                document.add(new Paragraph(" " + order.getPackageName(), fontBold12));
                if (ObjectUtils.isNotEmpty(order.getSurcharges())) {
                    Paragraph paragraph = new Paragraph("   • Dịch vụ đi kèm : " + String.join(", ", order.getSurcharges()
                            .stream()
                            .map(PackageSurchargeView.SurchargeChildView::getName)
                            .toList()), fontNormal10);
                    paragraph.setSpacingAfter(4f);
                    document.add(paragraph);
                }
            }

            document.add(lineParagraph);

            // --- THÔNG TIN NGƯỜI ĐẠI DIỆN (Dùng Table 4 cột) ---
            String[] headers = {"Ngày sử dụng", "Khách hàng", "Số điện thoại", "Email"};
            String[] values = {mailInfo.getCheckInDate(), mailInfo.getFullName(), "+" + mailInfo.getPhone(), mailInfo.getEmail()};
            generalInformationBlock(document, fontBold12, fontNormal10, "Thông tin người đại diện", headers, values);
            document.add(lineParagraph);

            // --- THÔNG TIN XUẤT HÓA ĐƠN GTGT
            if (invoice != null
                    && !StringUtils.isBlank(invoice.getCompanyName())
                    && !StringUtils.isBlank(invoice.getTaxCode())
                    && !StringUtils.isBlank(invoice.getEmail())
                    && !StringUtils.isBlank(invoice.getAddress())) {
                headers = new String[]{"Tên công ty", "Mã số thuế", "Email", "Địa chỉ"};
                values = new String[]{invoice.getCompanyName(), invoice.getTaxCode(), invoice.getEmail(), invoice.getAddress()};
                generalInformationBlock(document, fontBold12, fontNormal10, "Thông tin xuất hóa đơn GTGT", headers, values);
                document.add(lineParagraph);
            }

            // --- THÔNG TIN VÉ ---
            Font fontBlueBold = new Font(baseFont, 12, Font.NORMAL, blueSentrip);
            Phrase ticketInfo = new Phrase();
            ticketInfo.add(new Chunk("Thông tin vé ", fontBold12));
            int quantityTicket = orderList.stream().flatMap(o -> o.getTickets().stream()).mapToInt(t -> t.getQuantity() != null ? t.getQuantity() : 0).sum();
            ticketInfo.add(new Chunk("(" + quantityTicket + " vé)", fontBlueBold));
            Paragraph pTitle = new Paragraph(ticketInfo);
            pTitle.setSpacingAfter(8f);
            document.add(pTitle);

            Map<TicketBookingServiceImpl.Key, List<CreateBookingForm.Ticket>> map = orderList.stream()
                    .filter(order -> order != null && order.getTickets() != null)
                    .flatMap(order -> order.getTickets().stream())
                    .filter(ticket -> ticket != null
                            && ticket.getIdClassify() != null
                            && ticket.getClassify() != null)
                    .collect(Collectors.groupingBy(this::buildKey));
            for (Map.Entry<TicketBookingServiceImpl.Key, List<CreateBookingForm.Ticket>> entry : map.entrySet()) {
                TicketBookingServiceImpl.Key key = entry.getKey();
                List<CreateBookingForm.Ticket> tickets = entry.getValue();
                int quantity = tickets.stream().mapToInt(t -> t.getQuantity() != null ? t.getQuantity() : 0).sum();

                Phrase ticketInfo2 = new Phrase();
                ticketInfo2.add(new Chunk("  • " + key.classify() + " x ", fontNormal12));
                ticketInfo2.add(new Chunk(quantity < 10 ? "0" + quantity : String.valueOf(quantity), fontBold));
                Paragraph test = new Paragraph(ticketInfo2);
                test.setSpacingAfter(2f);
                document.add(test);
            }

            // --- THÔNG TIN LỊCH TRÌNH
            // Nếu là loại tour, du thuyền thì mới có khối này
            if (ObjectUtils.isNotEmpty(groupPackageSchedules)) {
                PdfPTable block = new PdfPTable(1);
                block.setWidthPercentage(100);
                block.setSpacingBefore(15);

                PdfPCell outerCell = new PdfPCell();
                outerCell.setBorder(Rectangle.NO_BORDER);
                outerCell.setPaddingLeft(15);
                outerCell.setPaddingBottom(20);
                outerCell.setCellEvent(new RoundedBorder());

                Paragraph titleSchedule = new Paragraph("Thông tin lịch trình", fontBold12);
                titleSchedule.setSpacingAfter(5);
                outerCell.addElement(titleSchedule);

                for (ProductGroupPackageSchedule productGroupPackageSchedule : groupPackageSchedules) {
                    Paragraph pDay = new Paragraph("Lịch trình (" + productGroupPackageSchedule.getProductPackage().getName() + "): " + productGroupPackageSchedule.getName(), fontNormal12);
                    pDay.setSpacingAfter(5);
                    outerCell.addElement(pDay);

                    PdfPTable timelineTable = new PdfPTable(2);
                    timelineTable.setWidths(new float[]{1, 30});
                    timelineTable.setWidthPercentage(100);

                    for (int i = 0; i < productGroupPackageSchedule.getInfoSchedules().size(); i++) {
                        ProductPackageInfoSchedule item = productGroupPackageSchedule.getInfoSchedules().get(i);
                        boolean isFirst = (i == 0);
                        boolean isLast = (i == productGroupPackageSchedule.getInfoSchedules().size() - 1);

                        PdfPCell iconCell = new PdfPCell();
                        iconCell.setBorder(Rectangle.NO_BORDER);
                        iconCell.setMinimumHeight(40);
                        iconCell.setCellEvent(new Timeline(isFirst, isLast, blueSentrip));
                        timelineTable.addCell(iconCell);

                        PdfPCell contentCell = new PdfPCell();
                        contentCell.setBorder(Rectangle.NO_BORDER);
                        contentCell.setPaddingTop(0f);
                        contentCell.setPaddingBottom(15);

                        Paragraph pTime = new Paragraph(item.getHours().format(DateTimeFormatter.ofPattern("HH:mm")), fontNormal10);
                        Paragraph pDesc = new Paragraph(item.getDescription(), fontNormal10);
                        pDesc.setSpacingBefore(10f);

                        contentCell.addElement(pTime);
                        contentCell.addElement(pDesc);
                        timelineTable.addCell(contentCell);
                    }
                    outerCell.addElement(timelineTable);
                }

                block.addCell(outerCell);
                document.add(block);
            }

            LineSeparator ls1 = new LineSeparator(0.5f, 100, BaseColor.WHITE, Element.ALIGN_CENTER, 5);
            Paragraph lineParagraph1 = new Paragraph();
            lineParagraph1.add(new Chunk(ls1));
            lineParagraph1.setSpacingAfter(2f);
            document.add(lineParagraph1);

            Product product = productRepository.getDetail(orderList.getFirst().getProductId());
            if (product != null && product.getStatus() == 2) {
                // --- CÁC ĐIỀU KHOẢN (Vòng lặp để tạo các mục giống nhau) ---
                for (ProductPolicies section : product.getProductPolicies()) {
                    PdfPTable block = new PdfPTable(1);
                    block.setWidthPercentage(100);
                    block.setKeepTogether(true);

                    PdfPCell titleCell = new PdfPCell(new Phrase(section.getProductTypePolicy().getName(), fontBold12));
                    titleCell.setBorder(Rectangle.NO_BORDER);
                    titleCell.setPaddingTop(9f);
                    titleCell.setPaddingBottom(4f);
                    block.addCell(titleCell);

                    String html = section.getValue()
                            .replaceAll("(?i)<br\\s*?/?>", "\n")
                            .replaceAll("(?i)</p>", "\n");
                    String plainText = Jsoup.parse(html).text();
                    PdfPCell contentCell = new PdfPCell(
                            new Phrase(plainText, fontNormal10)
                    );
                    contentCell.setBorder(Rectangle.NO_BORDER);
                    contentCell.setPaddingBottom(9f);
                    contentCell.setHorizontalAlignment(Element.ALIGN_JUSTIFIED);
                    block.addCell(contentCell);
                    document.add(block);
                }
            }
            document.close();
            writer.close();

            String fileName = "SenTrip_Thông tin đơn hàng_" + bookingOrder.getOrderCode() + ".pdf";
            String file = fileProxy.uploadFileStreamingBlocking(out.toByteArray(), fileName)
                    .stream().map(u -> applicationConfig.getCdnUrl() + "/" + u).toList().getFirst();
            attachFileUrls.add(file);

        } catch (Exception e) {
            log.info(e.getMessage());
        }
        if (!attachFileUrls.isEmpty()) {
            bookingOrder.setAttachFileUrls(
                    attachFileUrls.stream()
                            .map(url -> url.replace(applicationConfig.getCdnUrl(), ""))
                            .toList()
            );
            attachFileUrls.clear();
            bookingOrderRepository.save(bookingOrder);
        }
    }

    private void generalInformationBlock(Document document, Font fontSemiBold, Font fontMedium, String title, String[] headers, String[] values) throws DocumentException {
        document.add(new Paragraph(title, fontSemiBold));
        PdfPTable infoTable = new PdfPTable(4);
        infoTable.setWidthPercentage(100);
        infoTable.setSpacingBefore(5);

        float[] columnWidths = {2.5f, 2f, 2.5f, 3f};
        infoTable.setWidths(columnWidths);

        for (String h : headers) {
            PdfPCell hCell = new PdfPCell(new Phrase(h, fontMedium));
            hCell.setBorder(Rectangle.NO_BORDER);
            hCell.setPaddingBottom(5);
            infoTable.addCell(hCell);
        }
        for (String value : values) {
            PdfPCell vCell;
            vCell = new PdfPCell(new Phrase(value, fontMedium));
            vCell.setBorder(Rectangle.NO_BORDER);
            vCell.setPaddingTop(5);
            infoTable.addCell(vCell);
        }
        document.add(infoTable);
    }

    private TicketBookingServiceImpl.Key buildKey(CreateBookingForm.Ticket item) {
        Long idClassify = item.getIdClassify();
        String classify = item.getClassify();
        return new TicketBookingServiceImpl.Key(idClassify, classify);
    }
}
