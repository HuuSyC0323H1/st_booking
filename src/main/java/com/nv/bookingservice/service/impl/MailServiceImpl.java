package com.nv.bookingservice.service.impl;

import com.nv.bookingservice.api.forms.product.ApproveForm;
import com.nv.bookingservice.api.forms.ticket.BookingTicketMailInfo;
import com.nv.bookingservice.api.forms.ticket.BookingTicketSuccessMailInfo;
import com.nv.bookingservice.infrastructure.config.ApplicationConfig;
import com.nv.bookingservice.infrastructure.constants.BookingOrderStatus;
import com.nv.bookingservice.infrastructure.constants.BookingServiceStatus;
import com.nv.bookingservice.infrastructure.constants.MailType;
import com.nv.bookingservice.infrastructure.constants.PaymentStatus;
import com.nv.bookingservice.infrastructure.rabbitmq.message.MailInfoMessage;
import com.nv.bookingservice.infrastructure.rabbitmq.message.SendMailMessage;
import com.nv.bookingservice.infrastructure.rabbitmq.producer.SendMailProducer;
import com.nv.bookingservice.infrastructure.vntrip.constants.BookingType;
import com.nv.bookingservice.model.MailTemplate;
import com.nv.bookingservice.model.product.ProductPolicies;
import com.nv.bookingservice.repositories.product.ProductPoliciesRepository;
import com.nv.bookingservice.service.MailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author Tieppv
 * @date 11/24/2025 - 8:08 AM
 * Description:
 */
@Service
@RequiredArgsConstructor
@Slf4j
@SuppressWarnings({"java:S107"})
public class MailServiceImpl implements MailService {
    private final SendMailProducer sendMailProducer;
    private static final String ORDER_CODE_PARAM = "${orderCode}";
    private static final String CDN_URL_PARAM = "${cdnUrl}";
    private static final String PATH_ASSET_TEMPLATE = "/booking_ticket";
    private final ApplicationConfig applicationConfig;
    private final ProductPoliciesRepository productPoliciesRepository;

    @Value("${email.path.asset.url}")
    private String emailAssetUrl;

    @Override
    public void sendMailOrderTicketCreated(BookingTicketMailInfo bookingTicketMailInfo) {
        Resource resource = new ClassPathResource("templates/create-order-ticket.html");
        String html = "";
        try (InputStream is = resource.getInputStream()) {
            html = new String(is.readAllBytes(), StandardCharsets.UTF_8);
        } catch (Exception e) {
            log.error(e.getMessage());
        }

        html = html.replace(CDN_URL_PARAM, applicationConfig.getCdnUrl() + emailAssetUrl + PATH_ASSET_TEMPLATE);
        html = html.replace(ORDER_CODE_PARAM, bookingTicketMailInfo.getOrderCode());
        html = html.replace("${serviceName}", bookingTicketMailInfo.getServiceName());
        html = html.replace("${checkInDate}", bookingTicketMailInfo.getCheckInDate());
        html = html.replace("${ticketDetail}", bookingTicketMailInfo.getTicketDetail());
        html = html.replace("${totalPrice}", bookingTicketMailInfo.getTotalPrice());
        html = html.replace("${status}", bookingTicketMailInfo.getStatus());
        html = html.replace("${paymentDeadline}", bookingTicketMailInfo.getPaymentDeadline());

        SendMailMessage sendMailMessage = new SendMailMessage();
        sendMailMessage.setTo(bookingTicketMailInfo.getEmail());
        sendMailMessage.setType(BookingType.TICKET.getValue());
        sendMailMessage.setSubject("Mail nhắc nhở thanh toán");
        sendMailMessage.setHtmlContent(html);

        sendMailProducer.sendToQueue(sendMailMessage);
    }

    private String resultVariable (String variable) {
        if (StringUtils.isNotBlank(variable)) {
            return variable;
        }
        return StringUtils.EMPTY;
    }

    @Override
    public void sendMailOrderTicketSuccess(BookingTicketSuccessMailInfo bookingTicketSuccessMailInfo) {
        Resource resource = new ClassPathResource("templates/order-ticket-success.html");
        String html = "";
        try (InputStream is = resource.getInputStream()) {
            html = new String(is.readAllBytes(), StandardCharsets.UTF_8);
        } catch (Exception e) {
            log.error(e.getMessage());
        }

        html = html.replace(CDN_URL_PARAM, applicationConfig.getCdnUrl() + emailAssetUrl + PATH_ASSET_TEMPLATE);
        html = html.replace("${customerName}", bookingTicketSuccessMailInfo.getCustomerName());
        html = html.replace(ORDER_CODE_PARAM, bookingTicketSuccessMailInfo.getOrderCode());
        html = html.replace("${orderDate}", bookingTicketSuccessMailInfo.getCheckInDate());
        html = html.replace("${transactionNo}", bookingTicketSuccessMailInfo.getTicketDetail());
        html = html.replace("${bookingCode}", bookingTicketSuccessMailInfo.getBookingCode());
        html = html.replace("${paymentAmount}", bookingTicketSuccessMailInfo.getPaymentAmount());
        html = html.replace("${paymentMethod}", bookingTicketSuccessMailInfo.getPaymentMethod());
        html = html.replace("${paymentDate}", bookingTicketSuccessMailInfo.getPaymentDate());
        html = html.replace("${serviceName}", bookingTicketSuccessMailInfo.getServiceName());
        html = html.replace("${ticketDetail}", bookingTicketSuccessMailInfo.getTicketDetail());
        html = html.replace("${checkInDate}", bookingTicketSuccessMailInfo.getCheckInDate());
        html = html.replace("${siteAddress}", bookingTicketSuccessMailInfo.getSiteAddress());
        html = html.replace("${siteTime}", bookingTicketSuccessMailInfo.getSiteTime());
        html = html.replace("${htmlTicket}", bookingTicketSuccessMailInfo.getHtmlTicket());

        SendMailMessage sendMailMessage = new SendMailMessage();
        sendMailMessage.setTo(bookingTicketSuccessMailInfo.getEmail());
        sendMailMessage.setType(BookingType.TICKET.getValue());
        sendMailMessage.setSubject("Mail xác nhận thanh toán thành công");
        sendMailMessage.setHtmlContent(html);

        sendMailProducer.sendToQueue(sendMailMessage);
    }

    @Override
    public void sendMailOrderTicketCanceled(String customerName, String email, String orderCode, String reason, String timeRefund) {
        Resource resource = new ClassPathResource("templates/cancel-order-ticket.html");
        String html = "";
        try (InputStream is = resource.getInputStream()) {
            html = new String(is.readAllBytes(), StandardCharsets.UTF_8);
        } catch (Exception e) {
            log.error(e.getMessage());
        }

        html = html.replace(CDN_URL_PARAM, applicationConfig.getCdnUrl() + emailAssetUrl + PATH_ASSET_TEMPLATE);
        html = html.replace("${customerName}", customerName);
        html = html.replace(ORDER_CODE_PARAM, orderCode);
        html = html.replace("${reason}", reason);
        html = html.replace("${timeRefund}", timeRefund);

        SendMailMessage sendMailMessage = new SendMailMessage();
        sendMailMessage.setTo(email);
        sendMailMessage.setType(BookingType.TICKET.getValue());
        sendMailMessage.setSubject("Mail xác nhận hủy đơn hàng");
        sendMailMessage.setHtmlContent(html);

        sendMailProducer.sendToQueue(sendMailMessage);
    }

    @Override
    public void sendMail(MailTemplate mailTemplate, String typeMail, String mailReceiver, String productName, ApproveForm req, String programCode, String merchantName, String count, String url) {
        if (mailTemplate != null) {
            MailInfoMessage message = new MailInfoMessage();
            message.setType("SERVICE");

            Map<String, Object> data = new HashMap<>();

            String contentHtml = mailTemplate.getContentHtml()
                    .replace("${linkIcon}", applicationConfig.getCdnUrl() + "/" + mailTemplate.getIcon())
                    .replace("${linkLogo}", applicationConfig.getCdnUrl() + "/" + mailTemplate.getLogo())
                    .replace("${title}", mailTemplate.getTitle())
                    .replace("${count}", count != null ? count : " ")
                    .replace("${merchant}", merchantName)
                    .replace("${product}", productName)
                    .replace("${programCode}", programCode)
                    .replace("${programName}", productName)
                    .replace("${linkUrl}", url);
            if (Objects.equals(typeMail, MailType.APPROVE_SERVICE.getCode()) || Objects.equals(typeMail, MailType.APPROVE_PROGRAM.getCode())) {
                contentHtml = contentHtml
                        .replace("${hotline}", "")
                        .replace("${email}", "")
                        .replace("${url}", "");
            } else {
                contentHtml = contentHtml
                        .replace("${hotline}", mailTemplate.getPhone())
                        .replace("${email}", mailTemplate.getMailSupport())
                        .replace("${url}", applicationConfig.getCdnUrl());
            }
            if (req != null && req.getReason()!= null)
            {
                contentHtml = contentHtml.replace("${reason}", req.getReason());
            } else {
                contentHtml = contentHtml.replace("${reason}", "");
            }

            data.put("contentHtml", contentHtml);
            data.put("sender", mailTemplate.getSender());
            data.put("typeMail", typeMail);
            data.put("password", mailTemplate.getPassword());
            data.put("mailReceiver", mailReceiver);
            data.put("subject", mailTemplate.getSubject());

            message.setData(data);
            sendMailProducer.sendMailToQueue(message);
        }
    }

    @Override
    public void sendMailPaymentOrder(MailTemplate mailTemplate, BookingTicketMailInfo bookingTicketMailInfo) {
        MailInfoMessage message = new MailInfoMessage();
        message.setType("PAYMENT");

        Map<String, Object> data = new HashMap<>();
        String policy;
        String productType;
        if (Objects.equals(bookingTicketMailInfo.getPaymentStatus(), PaymentStatus.PENDING.getValue())
                || Objects.equals(bookingTicketMailInfo.getPaymentStatus(), PaymentStatus.SUCCESS.getValue())) {
            if (List.of("TICKET", "SPA").contains(bookingTicketMailInfo.getItems().getFirst().getProductTypeCode())) {
                productType = bookingTicketMailInfo.getItems().getFirst().getProductTypeCode();
                policy = "<tr>\n" +
                        "                <td colspan=\"2\" style=\"padding-bottom: 8px; padding-left: 24px; padding-right: 24px;\">\n" +
                        "                    <table width=\"100%\" border=\"0\" cellpadding=\"0\" cellspacing=\"0\">\n" +
                        "                        <tr>\n" +
                        "                            <td>\n" +
                        "                                <table width=\"100%\" border=\"0\" cellpadding=\"0\" cellspacing=\"0\">\n" +
                        "                                    <tr>\n" +
                        "                                        <td width=\"6\" style=\"background-color: #DD1F29; border-radius: 4px;\"></td>\n" +
                        "                                        <td style=\"padding-left: 12px;\">\n" +
                        "                                            <p\n" +
                        "                                                style=\"margin: 0 0 4px 0; color: #DD1F29; font-weight: 600; font-size: 16px;\">\n" +
                        "                                                Không hoàn hủy</p>\n" +
                        "                                            <p style=\"margin: 0; color: #000; font-weight: 500; font-size: 14px;\">\n" +
                        "                                                Vé sau khi phát hành sẽ không được hoàn hủy hoặc thay đổi</p>\n" +
                        "                                        </td>\n" +
                        "                                    </tr>\n" +
                        "                                </table>\n" +
                        "                            </td>\n" +
                        "                        </tr>\n" +
                        "                    </table>\n" +
                        "                </td>\n" +
                        "            </tr>";
            } else {
                productType = "";
                policy = "<tr>\n" +
                        "        <td colspan=\"2\" style=\"padding-bottom: 24px; padding-left: 24px; padding-right: 24px;\">\n" +
                        "            <table width=\"100%\" border=\"0\" cellpadding=\"0\" cellspacing=\"0\">\n" +
                        "                <tr>\n" +
                        "                    <td style=\"padding-bottom: 16px;\">\n" +
                        "                        <table width=\"100%\" border=\"0\" cellpadding=\"0\" cellspacing=\"0\">\n" +
                        "                            <tr>\n" +
                        "                                <td width=\"6\" style=\"background-color: #2A9F47; border-radius: 4px;\"></td>\n" +
                        "                                <td style=\"padding-left: 12px;\">\n" +
                        "                                    <p\n" +
                        "                                            style=\"margin: 0 0 4px 0; color: #2A9F47; font-weight: 600; font-size: 16px;\">\n" +
                        "                                        Hủy miễn phí</p>\n" +
                        "                                    <p style=\"margin: 0; color: #000; font-weight: 500; font-size: 14px;\">\n" +
                        "                                        Đến ${timeRefund} ngày ${dateRefund}</p>\n" +
                        "                                </td>\n" +
                        "                            </tr>\n" +
                        "                        </table>\n" +
                        "                    </td>\n" +
                        "                </tr>\n" +
                        "                <tr>\n" +
                        "                    <td>\n" +
                        "                        <table width=\"100%\" border=\"0\" cellpadding=\"0\" cellspacing=\"0\">\n" +
                        "                            <tr>\n" +
                        "                                <td width=\"6\" style=\"background-color: #DD1F29; border-radius: 4px;\"></td>\n" +
                        "                                <td style=\"padding-left: 12px;\">\n" +
                        "                                    <p\n" +
                        "                                            style=\"margin: 0 0 4px 0; color: #DD1F29; font-weight: 600; font-size: 16px;\">\n" +
                        "                                        Không hoàn hủy</p>\n" +
                        "                                    <p style=\"margin: 0; color: #000; font-weight: 500; font-size: 14px;\">\n" +
                        "                                        Từ ${timeNotRefund} ngày ${dateNotRefund}</p>\n" +
                        "                                </td>\n" +
                        "                            </tr>\n" +
                        "                        </table>\n" +
                        "                    </td>\n" +
                        "                </tr>\n" +
                        "            </table>\n" +
                        "        </td>\n" +
                        "    </tr>";
                policy = policy.replace("${timeRefund}", "15:00")
                        .replace("${dateRefund}", "26/01/2026")
                        .replace("${timeNotRefund}", "17:00")
                        .replace("${dateNotRefund}", "26/01/2026");
            }
        } else {
            productType = "";
            policy = "";
        }
        String itemsHtml = bookingTicketMailInfo.getItems().stream()
                .map(itemOrder -> {
                    String quantityText = itemOrder.getObjects().stream()
                            .map(o -> o.getObjectName() + " (x" + o.getQuantity() + ")")
                            .collect(Collectors.joining(" - "));
                    return mailTemplate.getItem().replace("${productThumbnail}", resultVariable(itemOrder.getProductThumbnail()))
                            .replace("${productName}", resultVariable(itemOrder.getProductName()))
                            .replace("${productType}", resultVariable(itemOrder.getProductTypeName()))
                            .replace("${packageName}", resultVariable(itemOrder.getProductPackageName()))
                            .replace("${surchargeList}", String.join(",", itemOrder.getSurcharges()))
                            .replace("${objectList}", quantityText);
                })
                .collect(Collectors.joining());

        String refundInfo = "";
        String isHavePaymentTime = "";
        String termsPolicy = "";

        if (bookingTicketMailInfo.getPaymentStatus().equals(PaymentStatus.SUCCESS.getValue())) {
            isHavePaymentTime = "<tr>\n" +
                                "    <td style=\"padding-bottom: 8px; color: #64748B; font-size: 14px;\">\n" +
                                "        Thời gian thanh toán\n" +
                                "    </td>\n" +
                                "    <td style=\"padding-bottom: 8px; color: #1C2434; font-size: 14px; text-align: right; font-weight: 600;\">\n" +
                                "        ${paymentTime}\n" +
                                "    </td>\n" +
                                "</tr>";
            isHavePaymentTime = isHavePaymentTime.replace("${paymentTime}", bookingTicketMailInfo.getPaymentTime());
            if ((mailTemplate.getCode().equals("USER_CANCEL") || mailTemplate.getCode().equals("ADMIN_CANCEL"))) {
                refundInfo = "<tr>\n" +
                        "                            <td colspan=\"2\"\n" +
                        "                                style=\"padding-bottom: 20px; padding-left: 24px; padding-right: 24px; font-size: 14px; color: #1C2434; line-height: 1.5;\">\n" +
                        "                                Trong trường hợp Quý khách đã thực hiện thanh toán, ${supplier} sẽ tiến hành hoàn tiền theo\n" +
                        "                                đúng chính sách hiện hành với thông tin như sau:\n" +
                        "                            </td>\n" +
                        "                        </tr>\n" +
                        "                        <tr>\n" +
                        "                            <td colspan=\"2\" style=\"padding-bottom:16px; padding-left: 24px; padding-right: 24px;\">\n" +
                        "                                <table width=\"100%\" border=\"0\" cellpadding=\"0\" cellspacing=\"0\"\n" +
                        "                                    style=\"border: 1px solid #EBEBEB; border-radius: 12px; padding: 16px;\">\n" +
                        "                                    <tr>\n" +
                        "                                        <td style=\"padding-bottom: 8px;\">\n" +
                        "                                            <p style=\"margin: 0 0 4px 0; color: #334155; font-weight: 700; font-size: 14px;\">\n" +
                        "                                                Hình thức hoàn tiền\n" +
                        "                                            </p>\n" +
                        "                                            <p style=\"margin: 0; color: #5C5C5C; font-size: 14px;\">\n" +
                        "                                                Qua tài khoản ngân hàng\n" +
                        "                                            </p>\n" +
                        "                                        </td>\n" +
                        "                                    </tr>\n" +
                        "                                    <tr>\n" +
                        "                                        <td style=\"padding-top: 8px;\">\n" +
                        "                                            <p style=\"margin: 0 0 4px 0; color: #334155; font-weight: 700; font-size: 14px;\">\n" +
                        "                                                Thời gian dự kiến\n" +
                        "                                            </p>\n" +
                        "                                            <p style=\"margin: 0; color: #5C5C5C; font-size: 14px;\">Từ 3 đến 5 ngày làm\n" +
                        "                                                việc, không bao gồm Thứ Bảy, Chủ Nhật và ngày Lễ Tết.</p>\n" +
                        "                                        </td>\n" +
                        "                                    </tr>\n" +
                        "                                </table>\n" +
                        "                            </td>\n" +
                        "                        </tr>";
                refundInfo = refundInfo.replace("${supplier}", "Sentrip");
            }
        } else {
            refundInfo = "Cảm ơn Quý khách đã tin tưởng và sử dụng dịch vụ của SenTrip.";
        }
        if (bookingTicketMailInfo.getServiceStatus() != null && BookingServiceStatus.IN_PROGRESS.getCode() == bookingTicketMailInfo.getServiceStatus()
                && Objects.equals(Integer.valueOf(BookingOrderStatus.EXPORT_TICKET.getValue()), bookingTicketMailInfo.getPaymentStatus())
                && !bookingTicketMailInfo.getAttachedFiles().isEmpty()) {
            Long productId = bookingTicketMailInfo.getItems().getFirst().getProductId();
            List<ProductPolicies> productPolicies = productPoliciesRepository.findByProductId(productId);
            BookingServiceStatus serviceStatus = BookingServiceStatus.fromValue(bookingTicketMailInfo.getServiceStatus());
            bookingTicketMailInfo.setStatus(serviceStatus.getDisplayName(productType));
            termsPolicy = productPolicies.stream().map(pp -> {
                String terms = "<tr>\n" +
                        "    <td colspan=\"2\" style=\"padding-bottom: 24px;  padding-left: 24px; padding-right: 24px;\">\n" +
                        "        <h3 style=\"margin: 0; font-size: 16px; font-weight: 600; color: #000;\">${policyName}\n" +
                        "        </h3>\n" +
                        "        <p style=\"margin-top: 4px; font-size: 14px;  color: #141414; \">\n" +
                        "            ${contentPolicy}\n" +
                        "        </p>\n" +
                        "    </td>\n" +
                        "</tr>";
                return terms.replace("${policyName}", pp.getProductTypePolicy().getName())
                        .replace("${contentPolicy}", pp.getValue());
            }).collect(Collectors.joining());

        }

        String contentHtml = mailTemplate.getContentHtml()
                .replace("${linkLogo}", applicationConfig.getCdnUrl() + "/" + mailTemplate.getLogo())
                .replace("${orderCode}", resultVariable(bookingTicketMailInfo.getOrderCode()))
                .replace("${orderStatusText}", Objects.equals(Integer.valueOf(BookingOrderStatus.EXPORT_TICKET.getValue()), bookingTicketMailInfo.getPaymentStatus()) ?
                        BookingOrderStatus.EXPORT_TICKET.getVietnamese() : resultVariable(PaymentStatus.fromValue(bookingTicketMailInfo.getPaymentStatus()).getVietnamese()))
                .replace("${checkInDate}", resultVariable(bookingTicketMailInfo.getCheckInDate()))
                .replace("${fullName}", resultVariable(bookingTicketMailInfo.getFullName()))
                .replace("${phone}", resultVariable(bookingTicketMailInfo.getPhone()))
                .replace("${email}", resultVariable(bookingTicketMailInfo.getEmail()))
                .replace("${item}", itemsHtml)
                .replace("${createdAt}", resultVariable(bookingTicketMailInfo.getCreatedAt()))
                .replace("${discountAmount}", StringUtils.isBlank(bookingTicketMailInfo.getDiscountAmount()) ? "0" : bookingTicketMailInfo.getDiscountAmount())
                .replace("${paymentAmount}", resultVariable(bookingTicketMailInfo.getTotalPrice()))
                .replace("${paymentTime}", resultVariable(bookingTicketMailInfo.getPaymentTime()))
                .replace("${bookingOrder}", resultVariable(bookingTicketMailInfo.getBookingOrder()))
                .replace("${savingAmount}", StringUtils.isBlank(bookingTicketMailInfo.getSavingAmount()) ? "0" : bookingTicketMailInfo.getSavingAmount())
                .replace("${policy}", policy)
                .replace("${refundInfo}", refundInfo)
                .replace("${termsPolicy}", termsPolicy)
                .replace("${isHavePaymentTime}", isHavePaymentTime)
                .replace("${paymentDeadline}", bookingTicketMailInfo.getPaymentDeadline())
                .replace("${requester}", resultVariable(bookingTicketMailInfo.getRequester()))
                .replace("${requestTime}", resultVariable(bookingTicketMailInfo.getRequestTime()))
                .replace("${reason}", resultVariable(bookingTicketMailInfo.getReason()))
                .replace("${url}", applicationConfig.getCdnUrl())
                .replace("${hotline}", mailTemplate.getPhone())
                .replace("${emailSupport}", mailTemplate.getMailSupport())
                .replace("${linkUrl}", "url")
                .replace("${supplier}", "Sentrip");


        data.put("contentHtml", contentHtml);
        data.put("sender", mailTemplate.getSender());
        data.put("typeMail", "");
        data.put("password", mailTemplate.getPassword());
        data.put("mailReceiver", bookingTicketMailInfo.getMailReceiver());
        data.put("subject", mailTemplate.getSubject());
        data.put("attachedFiles", bookingTicketMailInfo.getAttachedFiles());
        data.put("advertises", Collections.emptyList());
        message.setData(data);
        sendMailProducer.sendMailToQueue(message);
    }
}
