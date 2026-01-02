package com.nv.bookingservice.service.impl;

import com.nv.bookingservice.api.forms.product.ApproveForm;
import com.nv.bookingservice.api.view.user.UserInfo;
import com.nv.bookingservice.api.view.user.UserMerchantInfoRes;
import com.nv.bookingservice.infrastructure.constants.Constant;
import com.nv.bookingservice.infrastructure.constants.ErrorCode;
import com.nv.bookingservice.infrastructure.constants.MailType;
import com.nv.bookingservice.infrastructure.exception.NVException;
import com.nv.bookingservice.infrastructure.proxy.UserProxy;
import com.nv.bookingservice.infrastructure.rabbitmq.message.SentripNotifiMessage;
import com.nv.bookingservice.infrastructure.rabbitmq.producer.NotificationProducer;
import com.nv.bookingservice.model.MailTemplate;
import com.nv.bookingservice.model.product.Product;
import com.nv.bookingservice.model.product.ProductPackageProgram;
import com.nv.bookingservice.repositories.MailTemplateRepository;
import com.nv.bookingservice.service.MailService;
import com.nv.bookingservice.service.NotificationService;
import com.nv.bookingservice.utils.SecurityUtils;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class NotificationServiceImpl implements NotificationService {

    @Resource
    private MailService mailService;
    @Resource
    private MailTemplateRepository mailTemplateRepository;
    @Resource
    private NotificationProducer notificationProducer;
    @Resource
    private UserProxy userProxy;

    @Override
    public void sendNotificationAndMail(Product product, ProductPackageProgram program, HttpServletRequest request, String typeMail) {
        String token = SecurityUtils.getTokenFormHttpServletRequest(request);
        List<UserInfo> userInfos = userProxy.getUserAdmin(token);

        MailTemplate mailTemplate;
        UserMerchantInfoRes merchant;
        Map<String, Object> data = new HashMap<>();
        List<Map<String, Object>> accounts = new ArrayList<>();

        boolean sendNotification = false;
        if (MailType.APPROVE_SERVICE.getCode().equals(typeMail) && product != null && product.getStatus() == 1) {
            merchant = userProxy.getUserByUuid(product.getCreatedBy());
            if (merchant.getMerchant() == null) throw new NVException(ErrorCode.SC_UNAUTHORIZED);
            data.put("code", Constant.KeyAvailable.APPROVE_SERVICE);
            data.put("serviceId", product.getId());
            data.put("serviceName", product.getName());
            data.put("countRecordService", 1);
            for (UserInfo userInfo : userInfos) {
                if (userInfo != null && StringUtils.isNotBlank(userInfo.getEmail()) &&
                        (Constant.Account.ADMIN_INTERNAL_USER_SYSTEM.equals(userInfo.getRole()) || Constant.Account.ADMIN_INTERNAL_TOUR.equals(userInfo.getRole()))
                        && merchant.getMerchant() != null && StringUtils.isNotBlank(merchant.getMerchant().getNameBusiness())
                ) {
                    mailTemplate = mailTemplateRepository.findByCode(MailType.APPROVE_SERVICE.getCode());
                    mailService.sendMail(mailTemplate, MailType.APPROVE_SERVICE.getCode(), userInfo.getEmail(), product, new ApproveForm(), new ProductPackageProgram(), merchant.getMerchant().getNameBusiness());
                    Map<String, Object> account = new HashMap<>();
                    account.put("uuid", userInfo.getUuid());
                    accounts.add(account);
                    sendNotification = true;
                }
            }
        }

        if (MailType.APPROVE_PROGRAM.getCode().equals(typeMail) && product != null && program != null && program.getStatus() == 1) {
            merchant = userProxy.getUserByUuid(program.getCreatedBy());
            if (merchant.getMerchant() == null) throw new NVException(ErrorCode.SC_UNAUTHORIZED);
            data.put("code", Constant.KeyAvailable.APPROVE_PROGRAM);
            data.put("serviceId", product.getId());
            data.put("serviceName", product.getName());
            data.put("countRecordProgram", 1);
            for (UserInfo userInfo : userInfos) {
                if (userInfo != null && StringUtils.isNotBlank(userInfo.getEmail()) &&
                        (Constant.Account.ADMIN_INTERNAL_USER_SYSTEM.equals(userInfo.getRole()) || Constant.Account.ADMIN_INTERNAL_TOUR.equals(userInfo.getRole()))
                        && merchant.getMerchant() != null && StringUtils.isNotBlank(merchant.getMerchant().getNameBusiness())
                ) {
                    mailTemplate = mailTemplateRepository.findByCode(MailType.APPROVE_PROGRAM.getCode());
                    mailService.sendMail(mailTemplate, MailType.APPROVE_PROGRAM.getCode(), userInfo.getEmail(), product, new ApproveForm(), program, merchant.getMerchant().getNameBusiness());
                    Map<String, Object> account = new HashMap<>();
                    account.put("uuid", userInfo.getUuid());
                    accounts.add(account);
                    sendNotification = true;
                }
            }
        }
        if (Boolean.TRUE.equals(sendNotification)) {
            data.put("accounts", accounts);
            data.put("langCode", "vi");
            if (!accounts.isEmpty()) {
                SentripNotifiMessage sentripNotifiMessage = new SentripNotifiMessage();
                sentripNotifiMessage.setData(data);
                sentripNotifiMessage.setNotificationType("SERVICE");
                notificationProducer.sendToQueue(sentripNotifiMessage);
            }
        }
    }
}
