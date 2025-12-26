package com.nv.bookingservice.service.product.impl;

import com.nv.bookingservice.api.forms.product.ApproveForm;
import com.nv.bookingservice.api.forms.product.ProductPackageProgramForm;
import com.nv.bookingservice.api.forms.product.ProgramAdminApproveForm;
import com.nv.bookingservice.api.view.user.UserInfo;
import com.nv.bookingservice.api.view.user.UserMerchantInfoRes;
import com.nv.bookingservice.infrastructure.constants.Constant;
import com.nv.bookingservice.infrastructure.constants.ErrorCode;
import com.nv.bookingservice.infrastructure.constants.MailType;
import com.nv.bookingservice.infrastructure.constants.ProgramStatus;
import com.nv.bookingservice.infrastructure.exception.NVException;
import com.nv.bookingservice.infrastructure.proxy.UserProxy;
import com.nv.bookingservice.infrastructure.rabbitmq.message.SentripNotifiMessage;
import com.nv.bookingservice.infrastructure.rabbitmq.producer.NotificationProducer;
import com.nv.bookingservice.model.MailTemplate;
import com.nv.bookingservice.model.product.Product;
import com.nv.bookingservice.repositories.MailTemplateRepository;
import com.nv.bookingservice.repositories.product.ObjectPriceRepository;
import com.nv.bookingservice.repositories.product.ProductRepository;
import com.nv.bookingservice.service.MailService;
import com.nv.bookingservice.service.product.PackageProgramService;
import io.micrometer.common.util.StringUtils;
import jakarta.annotation.Resource;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class PackageProgramServiceImpl implements PackageProgramService {
    @Resource
    private ProductRepository productRepository;
    @Resource
    private ObjectPriceRepository objectPriceRepository;
    @Resource
    private MailService mailService;

    @Resource
    private MailTemplateRepository mailTemplateRepository;

    @Resource
    private UserProxy userProxy;

    @Resource
    private NotificationProducer notificationProducer;

    @Override
    @Transactional
    public Boolean approveProgram(ApproveForm request) {
        Product product = productRepository.getDetail(request.getId().intValue());
        if (product == null) {
            throw new NVException(ErrorCode.PRODUCT_NOT_FOUND);
        }
        ProgramStatus currentStatus = ProgramStatus.fromValue(product.getStatus());
        ProgramStatus newStatus = ProgramStatus.fromValue(request.getStatus());
        if (currentStatus != ProgramStatus.PENDING) {
            throw new NVException(ErrorCode.INVALID_STATUS);
        }
        if (newStatus != ProgramStatus.RUNNING && newStatus != ProgramStatus.REJECTED) {
            throw new NVException(ErrorCode.INVALID_STATUS);
        }
        if (newStatus == ProgramStatus.RUNNING) {
            verifyopenSale(product.getId().intValue());
            sendNotificationSubmitForApproval(product);
        }
        if(newStatus== ProgramStatus.REJECTED){
            verifyopenSale(product.getId().intValue());
            sendNotificationSubmitForApproval(product);
        }
        product.setStatus(newStatus.getValue());
        product.setUpdatedAt(LocalDateTime.now());
        productRepository.save(product);

        return true;
    }


    @Override
    public Boolean approveUpdateProgram(List<ProductPackageProgramForm> request) {
        return null;
    }

    @Override
    @Transactional
    public Boolean openSale(ProgramAdminApproveForm request) {
        Product product = productRepository.getDetail(request.getId().intValue());
        if (product == null) {
            throw new NVException(ErrorCode.PRODUCT_NOT_FOUND);
        }

        if (request.getObjectPrices() == null || request.getObjectPrices().isEmpty()) {
            throw new NVException(ErrorCode.OBJECT_PRICE_REQUIRED);
        }
        Long productId = product.getId();

        for (ProgramAdminApproveForm.PlatFormFeeForm feeForm : request.getObjectPrices()) {

            if (feeForm.getId() == null) {
                throw new NVException(ErrorCode.OBJECT_PRICE_NOT_FOUND);
            }

            if (feeForm.getPlatformFee() == null) {
                throw new NVException(ErrorCode.PLATFORM_FEE_REQUIRED);
            }

            int updated = objectPriceRepository.updatePlatformFeeByProduct(
                    feeForm.getId(),
                    productId,
                    feeForm.getPlatformFee(),
                    "admin"
            );

            if (updated == 0) {
                throw new NVException(ErrorCode.OBJECT_PRICE_NOT_FOUND);
            }
        }
//        sendNotificationSubmitForApproval(product);
        return true;
    }
    private void sendNotificationSubmitForApproval(Product product) {
        String accountUuid = product.getCreatedBy();
        if (StringUtils.isBlank(accountUuid)) return;
        UserMerchantInfoRes merchant = userProxy.getUserByUuid(accountUuid);
        if (merchant == null || StringUtils.isBlank(merchant.getEmail())) return;
        MailTemplate mailTemplate =
                mailTemplateRepository.findByCode(
                        MailType.APPROVE_SERVICE.getCode()
                );
        mailService.sendMail(
                mailTemplate,
                MailType.APPROVE_SERVICE.getCode(),
                merchant.getEmail(),
                product,
                merchant.getMerchant().getNameBusiness()
        );
        Map<String, Object> data = new HashMap<>();
        data.put("code", Constant.KeyAvailable.APPROVE_SERVICE);
        data.put("serviceId", product.getId());
        data.put("serviceName", product.getName());
        data.put("langCode", "vi");
        Map<String, Object> account = new HashMap<>();
        account.put("uuid", merchant.getUuid());
        data.put("accounts", List.of(account));
        SentripNotifiMessage message = new SentripNotifiMessage();
        message.setNotificationType("SERVICE");
        message.setData(data);
        notificationProducer.sendToQueue(message);
    }

    @Override
    @Transactional
    public Boolean verifyopenSale(Integer id) {
        Product product = productRepository.getDetail(id);
        if (product == null) {
            throw new NVException(ErrorCode.PRODUCT_NOT_FOUND);
        }
        product.getProductPackages().forEach(productPackage ->
                productPackage.getPackagePrograms().forEach(program ->
                        program.getObjectPrices().forEach(objectPrice -> {
                            if (objectPrice.getPlatformFee() == null) {
                                throw new NVException(ErrorCode.PLATFORM_FEE_REQUIRED);
                            }
                        })
                )
        );
        productRepository.save(product);
        return true;
    }

}
