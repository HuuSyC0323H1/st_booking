package com.nv.bookingservice.service.product.impl;

import com.nv.bookingservice.api.forms.product.SurchargeCreateForm;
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

@Slf4j
@Service
public class SurchargeServiceImpl implements SurchargeService {
    @Resource
    SurchargeRepository surchargeRepository;

    @Override
    public List<Surcharge> getList(){
        try {
            String uuidAccount = SecurityUtils.getUuidKeycloak();
            return surchargeRepository.findByCreatedBy(uuidAccount);
        }catch (NVException e){
            log.error(e.getMessage(), e);
            return null;
        }
    }
    @Override
    public Surcharge create(SurchargeCreateForm form) {

        if (surchargeRepository.existsByName(form.getName())) {
            throw new NVException(ErrorCode.NAME_ALREADY_EXISTS);
        }
        String uuidAccount = SecurityUtils.getUuidKeycloak();
        Surcharge surcharge = Surcharge.builder()
                .name(form.getName())
                .description(form.getDescription())
                .createdAt(LocalDateTime.now())
                .createdBy(uuidAccount)
                .build();
        return surchargeRepository.save(surcharge);
    }
}
