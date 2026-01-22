package com.nv.bookingservice.service.product.impl;

import com.nv.bookingservice.api.forms.product.SurchargeCreateForm;
import com.nv.bookingservice.infrastructure.constants.Constant;
import com.nv.bookingservice.infrastructure.constants.ErrorCode;
import com.nv.bookingservice.infrastructure.exception.NVException;
import com.nv.bookingservice.model.product.Surcharge;
import com.nv.bookingservice.repositories.product.SurchargeRepository;
import com.nv.bookingservice.service.product.SurchargeService;
import com.nv.bookingservice.utils.SecurityUtils;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

@Slf4j
@Service
public class SurchargeServiceImpl implements SurchargeService {
    @Resource
    SurchargeRepository surchargeRepository;
    @Override
    public List<Surcharge> getList() {
        Integer typeRole = SecurityUtils.getTypeRole();
        if (Constant.Account.ADMIN_INTERNAL_TOUR.equals(typeRole)) {
            return surchargeRepository.findAll();
        }
        String uuidAccount = SecurityUtils.getUuidKeycloak();
        return surchargeRepository.findByCreatedBy(uuidAccount);
    }

    @Override
    public Surcharge create(SurchargeCreateForm form) {
        String uuidAccount = SecurityUtils.getUuidKeycloak();
        Integer typeRole = SecurityUtils.getTypeRole();
        String name = form.getName().trim();
        if (Objects.requireNonNull(name).length() > 200) {
            throw new NVException(ErrorCode.SURCHARGE_NAME_TOO_LONG);
        }
        String regex = "^(?=.*[A-Za-z0-9À-ỹ])[A-Za-z0-9À-ỹ\\s]+$";
        if (!name.matches(regex)) {
            throw new NVException(ErrorCode.SURCHARGE_NAME_INVALID_FORMAT);
        }
        if (Constant.Account.ADMIN_INTERNAL_TOUR.equals(typeRole)) {
            if (surchargeRepository.existsByNameIgnoreCase(name)) {
                throw new NVException(ErrorCode.NAME_ALREADY_EXISTS);
            }
        }
        else {
            if (surchargeRepository.existsByNameIgnoreCaseAndCreatedBy(name, uuidAccount)) {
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

}
