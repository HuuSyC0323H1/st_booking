package com.nv.bookingservice.infrastructure.schedule;

import com.nv.bookingservice.api.forms.product.ApproveForm;
import com.nv.bookingservice.api.view.user.UserMerchantInfoRes;
import com.nv.bookingservice.infrastructure.config.ApplicationConfig;
import com.nv.bookingservice.infrastructure.constants.MailType;
import com.nv.bookingservice.infrastructure.proxy.UserProxy;
import com.nv.bookingservice.model.MailTemplate;
import com.nv.bookingservice.model.Province;
import com.nv.bookingservice.model.document.Region;
import com.nv.bookingservice.repositories.MailTemplateRepository;
import com.nv.bookingservice.repositories.ProvinceRepository;
import com.nv.bookingservice.repositories.nosql.RegionRepository;
import com.nv.bookingservice.repositories.product.ProductPackageProgramRepository;
import com.nv.bookingservice.repositories.product.ProductRepository;
import com.nv.bookingservice.service.BankService;
import com.nv.bookingservice.service.CartService;
import com.nv.bookingservice.service.MailService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
public class BookingScan {

    @Resource
    private ApplicationConfig applicationConfig;
    @Resource
    private ProductRepository productRepository;
    @Resource
    private ProductPackageProgramRepository productPackageProgramRepository;
    @Resource
    private MailTemplateRepository mailTemplateRepository;
    @Resource
    private UserProxy userProxy;
    @Resource
    private MailService mailService;
    @Resource
    private CartService cartService;
    @Resource
    private BankService bankService;
    @Autowired
    private RegionRepository regionRepository;
    @Autowired
    private ProvinceRepository provinceRepository;

    @Scheduled(cron = "${cron.schedule}")
//    @EventListener(ApplicationReadyEvent.class)
    public void bookingScan() {
        // quét toàn bộ dịch vụ và chương trình mở bán chưa được duyệt
        Long countUnapprovedProduct = productRepository.countProductByStatus(1);
        Long countUnapprovedProductPackagePrograms = productPackageProgramRepository.countProductPackageProgramByStatus(1);

        if (countUnapprovedProduct == 0 || countUnapprovedProductPackagePrograms == 0) return;
        List<UserMerchantInfoRes> userAdmins = userProxy.getUserAdmin();
        if (userAdmins.isEmpty()) return;
        MailTemplate mailRequestProduct = mailTemplateRepository.findByCode(MailType.APPROVE_SERVICE.getCode());
        MailTemplate mailRequestProgram = mailTemplateRepository.findByCode(MailType.APPROVE_PROGRAM.getCode());
        userAdmins.forEach(user -> {
            if (countUnapprovedProduct > 0) {
                mailService.sendMail(
                        mailRequestProduct,
                        MailType.APPROVE_SERVICE.getCode(),
                        user.getEmail(),
                        "",
                        new ApproveForm(),
                        "",
                        "",
                        countUnapprovedProduct < 10 ? "0" + countUnapprovedProduct : countUnapprovedProduct.toString(),
                        applicationConfig.getToolUrl() + "/services"
                );
            }
            if (countUnapprovedProductPackagePrograms > 0) {
                mailService.sendMail(
                        mailRequestProgram,
                        MailType.APPROVE_PROGRAM.getCode(),
                        user.getEmail(),
                        "",
                        new ApproveForm(),
                        "",
                        "",
                        countUnapprovedProductPackagePrograms < 10 ? "0" + countUnapprovedProductPackagePrograms : countUnapprovedProductPackagePrograms.toString(),
                        applicationConfig.getToolUrl() + "/programs"
                );
            }
        });
    }

    @Scheduled(cron = "${card.schedule}")
    public void cardScan() {
        cartService.updateExpiredTickets();
    }

    @Scheduled(cron = "${sync.bank.schedule}")
    public void syncBank() {
        bankService.sync();
    }

//    @EventListener(ApplicationReadyEvent.class)
    public void init() {
        List<Region> regions = regionRepository.findByDeleteAtIsNullAndLangCodeIsVN();
        for (Region region : regions) {
            Province province = provinceRepository.findByCodeRegion(region.getCodeName());
            if (province == null) continue;
            log.info("province: {}", province);
            region.setMappingLocation(province.getId());
            regionRepository.save(region);
        }
        log.info("regions size: {}", regions.size());
    }
}
