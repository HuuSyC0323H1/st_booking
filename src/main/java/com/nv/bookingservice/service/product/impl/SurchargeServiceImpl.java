package com.nv.bookingservice.service.product.impl;
import com.nv.bookingservice.api.forms.product.SurchargeCreateForm;
import com.nv.bookingservice.api.view.user.UserMerchantInfoRes;
import com.nv.bookingservice.infrastructure.constants.Constant;
import com.nv.bookingservice.infrastructure.constants.ErrorCode;
import com.nv.bookingservice.infrastructure.exception.NVException;
import com.nv.bookingservice.infrastructure.proxy.UserProxy;
import com.nv.bookingservice.model.product.Surcharge;
import com.nv.bookingservice.repositories.product.SurchargeRepository;
import com.nv.bookingservice.service.product.SurchargeService;
import com.nv.bookingservice.utils.SecurityUtils;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

@Slf4j
@Service
public class SurchargeServiceImpl implements SurchargeService {
    @Resource
    SurchargeRepository surchargeRepository;
    @Resource
    private UserProxy userProxy;

    @Override
    public List<Surcharge> getList(String merchantUuid) {
        String currentUuid = SecurityUtils.getUuidKeycloak();
        Integer currentRole = SecurityUtils.getTypeRole();
        List<Surcharge> all = surchargeRepository.findAll(
                Sort.by(Sort.Direction.DESC, "createdAt")
                );
        if (Constant.Account.ADMIN_INTERNAL_TOUR.equals(currentRole)) {
            if (merchantUuid == null || merchantUuid.isBlank()) {
                return List.of();
            }
            return all.stream()
                    .filter(s ->
                            merchantUuid.equals(s.getCreatedBy()) || Objects.equals(currentUuid, s.getCreatedBy())
                    )
                    .toList();
        }
        return all.stream()
                .filter(s -> {
                    String createdBy = s.getCreatedBy();
                    if (createdBy == null) return false;
                    UserMerchantInfoRes creator =
                            userProxy.getUserByUuid(createdBy);
                    if (creator == null) return false;
                    if (Constant.Account.ADMIN_INTERNAL_TOUR
                            .equals(creator.getTypeRole())) {
                        return true;
                    }
                    return createdBy.equals(currentUuid);
                })
                .toList();
    }
    @Override
    public Surcharge create(SurchargeCreateForm form) {
        String uuidAccount = SecurityUtils.getUuidKeycloak();
        Integer typeRole = SecurityUtils.getTypeRole();
        String name = form.getName().trim();
        if (name.length() > 200) {
            throw new NVException(ErrorCode.SURCHARGE_NAME_TOO_LONG);
        }
        String regex = "^(?=.*[A-Za-z0-9À-ỹ])[A-Za-z0-9À-ỹ\\s]+$";
        if (!name.matches(regex)) {
            throw new NVException(ErrorCode.SURCHARGE_NAME_INVALID_FORMAT);
        }
        String normalizedNewName = normalizeName(name);
        if (Constant.Account.ADMIN_INTERNAL_TOUR.equals(typeRole)) {

            boolean existed = surchargeRepository.findAll()
                    .stream()
                    .anyMatch(s ->
                            normalizeName(s.getName()).equals(normalizedNewName)
                    );
            if (existed) {
                throw new NVException(ErrorCode.NAME_ALREADY_EXISTS);
            }

        }
        else {
            boolean existedAdmin = surchargeRepository.findAll()
                    .stream()
                    .filter(s -> {
                        String createdBy = s.getCreatedBy();
                        if (createdBy == null) return false;
                        UserMerchantInfoRes creator =
                                userProxy.getUserByUuid(createdBy);
                        return Constant.Account.ADMIN_INTERNAL_TOUR
                                .equals(creator.getTypeRole());
                    })
                    .anyMatch(s ->
                            normalizeName(s.getName()).equals(normalizedNewName)
                    );

            if (existedAdmin) {
                throw new NVException(ErrorCode.NAME_ALREADY_EXISTS);
            }
            boolean existedSelf = surchargeRepository.findByCreatedBy(uuidAccount)
                    .stream()
                    .anyMatch(s ->
                            normalizeName(s.getName()).equals(normalizedNewName)
                    );

            if (existedSelf) {
                throw new NVException(ErrorCode.NAME_ALREADY_EXISTS);
            }
        }

        Surcharge surcharge = Surcharge.builder()
                .name(name)
                .description(form.getDescription())
                .createdAt(LocalDateTime.now())
                .createdBy(uuidAccount)
                .build();

        return surchargeRepository.save(surcharge);
    }
    private String normalizeName(String name) {
        return name
                .trim()
                .replaceAll("\\s+", "")
                .toLowerCase();
    }
}
