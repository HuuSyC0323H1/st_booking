package com.nv.bookingservice.service.impl;

import com.nv.bookingservice.api.forms.product.ApproveForm;
import com.nv.bookingservice.api.forms.ticket.BookingTicketMailInfo;
import com.nv.bookingservice.api.forms.ticket.BookingTicketSuccessMailInfo;
import com.nv.bookingservice.infrastructure.config.ApplicationConfig;
import com.nv.bookingservice.infrastructure.constants.MailType;
import com.nv.bookingservice.infrastructure.constants.ProductStatus;
import com.nv.bookingservice.infrastructure.constants.ProgramStatus;
import com.nv.bookingservice.infrastructure.rabbitmq.message.MailInfoMessage;
import com.nv.bookingservice.infrastructure.rabbitmq.message.SendMailMessage;
import com.nv.bookingservice.infrastructure.rabbitmq.producer.SendMailProducer;
import com.nv.bookingservice.infrastructure.vntrip.constants.BookingType;
import com.nv.bookingservice.model.MailTemplate;
import com.nv.bookingservice.model.product.Product;
import com.nv.bookingservice.model.product.ProductPackageProgram;
import com.nv.bookingservice.service.MailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * @author Tieppv
 * @date 11/24/2025 - 8:08 AM
 * Description:
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class MailServiceImpl implements MailService {
    private final SendMailProducer sendMailProducer;
    private static final String ORDER_CODE_PARAM = "${orderCode}";
    private static final String CDN_URL_PARAM = "${cdnUrl}";
    private static final String PATH_ASSET_TEMPLATE = "/booking_ticket";
    private final ApplicationConfig applicationConfig;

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
    public void sendMail(MailTemplate mailTemplate, String typeMail, String mailReceiver, Product product, ApproveForm req, ProductPackageProgram program, String merchantName) {
        if (mailTemplate != null) {
            MailInfoMessage message = new MailInfoMessage();
            message.setType("SERVICE");

            Map<String, Object> data = new HashMap<>();

            String contentHtml = mailTemplate.getContentHtml()
                    .replace("${linkIcon}", applicationConfig.getCdnUrl() + "/" + mailTemplate.getIcon())
                    .replace("${linkLogo}", applicationConfig.getCdnUrl() + "/" + mailTemplate.getLogo())
                    .replace("${title}", mailTemplate.getTitle())
                    .replace("${merchant}", merchantName)
                    .replace("${product}", product.getName());
            if (program.getCode() != null) {
                contentHtml = contentHtml
                        .replace("${programCode}", program.getCode())
                        .replace("${programName}", product.getName())
                        .replace("${linkUrl}", "https://ecommerce-platform-dev.sentrip.vn/programs/edit/"+program.getId());
            } else {
                contentHtml = contentHtml
                        .replace("${programName}", "")
                        .replace("${programCode}", "")
                        .replace("${linkUrl}", "https://ecommerce-platform-dev.sentrip.vn/services/detail/"+product.getId());
            }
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
            if (req.getReason()!= null)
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
}
