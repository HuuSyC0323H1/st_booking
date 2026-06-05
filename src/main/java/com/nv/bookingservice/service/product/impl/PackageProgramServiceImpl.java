package com.nv.bookingservice.service.product.impl;

import com.nv.bookingservice.api.forms.product.ApproveForm;
import com.nv.bookingservice.api.forms.product.ProgramAdminApproveForm;
import com.nv.bookingservice.api.view.user.UserMerchantInfoRes;
import com.nv.bookingservice.infrastructure.config.ApplicationConfig;
import com.nv.bookingservice.infrastructure.constants.*;
import com.nv.bookingservice.infrastructure.exception.NVException;
import com.nv.bookingservice.infrastructure.proxy.UserProxy;
import com.nv.bookingservice.infrastructure.rabbitmq.message.SentripNotifiMessage;
import com.nv.bookingservice.infrastructure.rabbitmq.producer.NotificationProducer;
import com.nv.bookingservice.model.MailTemplate;
import com.nv.bookingservice.model.product.ApprovalReason;
import com.nv.bookingservice.model.product.Product;
import com.nv.bookingservice.model.product.ProductPackageProgram;
import com.nv.bookingservice.model.product.ProductPackageProgramStages;
import com.nv.bookingservice.repositories.MailTemplateRepository;
import com.nv.bookingservice.repositories.product.ApprovalReasonRepository;
import com.nv.bookingservice.repositories.product.ObjectPriceRepository;
import com.nv.bookingservice.repositories.product.ProductPackageProgramRepository;
import com.nv.bookingservice.repositories.product.ProductRepository;
import com.nv.bookingservice.service.MailService;
import com.nv.bookingservice.service.product.PackageProgramService;
import com.nv.bookingservice.service.product.ProductService;
import com.nv.bookingservice.utils.SecurityUtils;
import io.micrometer.common.util.StringUtils;
import jakarta.annotation.Resource;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Slf4j
@Service
public class PackageProgramServiceImpl implements PackageProgramService {
    @Resource
    private ProductRepository productRepository;
    @Resource
    private ProductPackageProgramRepository productPackageProgramRepository;
    @Resource
    private ApprovalReasonRepository approvalReasonRepository;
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
    @Resource
    private ApplicationConfig applicationConfig;
    @Resource
    private ProductService productService;

    @Override
    @Transactional
    public Boolean approveProgram(ApproveForm request) {
        if(request.getStatus()== null){
            throw new NVException(ErrorCode.STATUS_REQUIRED);
        }
        ProductPackageProgram program =
                productPackageProgramRepository.findById(request.getId())
                        .orElseThrow(() -> new NVException(ErrorCode.PROGRAM_NOT_FOUND));
        Product product = productRepository.findById(program.getProductId())
                .orElseThrow(
                        () -> new NVException(ErrorCode.PRODUCT_NOT_FOUND)
                );
        if(product.getStatus() != 2){
            throw new NVException(ErrorCode.PRODUCT_NOT_APPROVED);

        }
        ProgramStatus newStatus = ProgramStatus.fromValue(request.getStatus());
        if (newStatus != ProgramStatus.RUNNING
                && newStatus != ProgramStatus.REJECTED
                && newStatus != ProgramStatus.PENDING) {
            throw new NVException(ErrorCode.STATUS_INVALID);
        }
        if (newStatus == ProgramStatus.RUNNING) {
            verifyOpenSale(request.getId());
        }
        if (newStatus == ProgramStatus.REJECTED && StringUtils.isBlank(request.getReason())) {
            throw new NVException(ErrorCode.REASON_REQUIRED);
        }
        program.setStatus(newStatus.getValue());
        program.setUpdatedAt(LocalDateTime.now());
        productPackageProgramRepository.save(program);
        if (newStatus == ProgramStatus.REJECTED) {
            UserMerchantInfoRes merchant = userProxy.getUserByUuid(program.getCreatedBy());
            ApprovalReason ar = new ApprovalReason();
            ar.setTargetType(ApprovalTargetType.PROGRAM);
            ar.setTargetId(program.getId());
            ar.setStatus(request.getStatus());
            ar.setReason(request.getReason());
            ar.setCreatedAt(LocalDateTime.now());
            ar.setCreatedBy(merchant.getUserName());
            approvalReasonRepository.save(ar);
        }
        boolean shouldSendNotify = true;
        String accountUuid = product.getCreatedBy();
        if (org.apache.commons.lang3.StringUtils.isNotBlank(accountUuid)) {
            UserMerchantInfoRes userInfo = userProxy.getUserByUuid(accountUuid);
            if (userInfo != null) {
                Integer typeRole = userInfo.getTypeRole();
                if (Constant.Account.ADMIN_INTERNAL_TOUR.equals(typeRole)) {
                    shouldSendNotify = false;
                }
            }
        }
        if (shouldSendNotify) {
            sendNotificationSubmitForApproval(product, program, request);
        }
        return true;
    }

    @Override
    @Transactional
    public Boolean openSale(ProgramAdminApproveForm request) {
        Product product = productRepository.getDetail(request.getId());
        String uuidAccount = SecurityUtils.getUuidKeycloak();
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
                    uuidAccount
            );

            if (updated == 0) {
                throw new NVException(ErrorCode.OBJECT_PRICE_NOT_FOUND);
            }
        }
        return true;
    }

    public void sendNotificationSubmitForApproval(Product product, ProductPackageProgram program, ApproveForm request) {
        String mailType = getMailType(program);
        String accountUuid = product.getCreatedBy();
        if (io.micrometer.common.util.StringUtils.isBlank(accountUuid)) {
            return;
        }
        UserMerchantInfoRes creator = userProxy.getUserByUuid(accountUuid);
        if (Constant.Account.ADMIN_INTERNAL_TOUR.equals(creator.getTypeRole())) {
            return;
        }
        if (io.micrometer.common.util.StringUtils.isBlank(accountUuid)) return;
        UserMerchantInfoRes merchant = userProxy.getUserByUuid(accountUuid);
        if (merchant == null || io.micrometer.common.util.StringUtils.isBlank(merchant.getEmail())) return;
        MailTemplate mailTemplate = mailTemplateRepository.findByCode(
                mailType
        );
        mailService.sendMail(
                mailTemplate,
                mailType,
                merchant.getEmail(),
                product.getName(),
                request,
                program.getCode(),
                merchant.getMerchant().getName(),
                null,
                applicationConfig.getToolUrl() + "/programs/edit/" + program.getId()
        );
        if (StringUtils.isNotBlank(mailType)) {
            Map<String, Object> data = new HashMap<>();
            data.put("code", mailType);
            data.put("serviceId", product.getId());
            data.put("serviceName", product.getName());
            data.put("langCode", "vi");
            Map<String, Object> account = new HashMap<>();
            account.put("uuid", merchant.getUuid());
            data.put("accounts", List.of(account));
            SentripNotifiMessage message = new SentripNotifiMessage();
            String className = this.getClass().getSimpleName();
            String methodName = Thread.currentThread().getStackTrace()[1].getMethodName();
            message.setNotificationType("SERVICE");
            message.setData(data);
            message.setInfo(String.join(" - ", List.of(methodName, className)));
            notificationProducer.sendToQueue(message);
        }
    }

    private String getMailType(ProductPackageProgram program) {
        String mailType;
        if (Objects.equals(program.getStatus(), ProgramStatus.PENDING.getValue())) {
            mailType = MailType.APPROVE_PROGRAM.getCode();
        } else if (Objects.equals(program.getStatus(), ProgramStatus.RUNNING.getValue())) {
            mailType = MailType.PROGRAM_SUCCESS_MERCHANT.getCode();
        } else if (Objects.equals(program.getStatus(), ProgramStatus.STOPPED.getValue())) {
            mailType = null;
        } else {
            mailType = MailType.REJECT_PROGRAM_MERCHANT.getCode();
        }
        return mailType;
    }

    public void verifyOpenSale(Long programId) {
        ProductPackageProgram program = productPackageProgramRepository.findById(programId).orElseThrow(() -> new NVException(ErrorCode.PROGRAM_NOT_FOUND));
        List<Long> stageIdsFinal = program.getProductPackageProgramStageList()
                .stream()
                .map(ProductPackageProgramStages::getId)
                .toList();
        Long objectPriceList = objectPriceRepository.countObjectPriceMissingPlatformFeeByProgramStageIds(stageIdsFinal);
        if (objectPriceList > 0) {
            throw new NVException(ErrorCode.PLATFORM_FEE_REQUIRED);
        }
    }

    @Override
    public Boolean stopProgram(ApproveForm request) {
        ProductPackageProgram program =
                productPackageProgramRepository.findById(request.getId())
                        .orElseThrow(() -> new NVException(ErrorCode.PROGRAM_NOT_FOUND));
        Product product = productRepository.findById(program.getProductId())
                .orElseThrow(
                        () -> new NVException(ErrorCode.PRODUCT_NOT_FOUND)
                );
        if (program.getStatus() == 4) {
            program.setStatus(2);
        } else if (program.getStatus() == 2) {
            program.setStatus(4);
        }
        ProgramStatus statusName = ProgramStatus.fromValue(program.getStatus());
        if (statusName == ProgramStatus.RUNNING) {
            verifyOpenSale(product.getId());
        }
        program.setUpdatedAt(LocalDateTime.now());
        productPackageProgramRepository.save(program);
        sendNotificationSubmitForApproval(product, program, request);
        productService.findUserViewProduct(product.getId());
        return true;
    }
}
