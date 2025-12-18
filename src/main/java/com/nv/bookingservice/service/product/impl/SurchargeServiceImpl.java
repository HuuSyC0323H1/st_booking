package com.nv.bookingservice.service.product.impl;

import com.nv.bookingservice.infrastructure.exception.NVException;
import com.nv.bookingservice.model.product.Surcharge;
import com.nv.bookingservice.repositories.product.SurchargeRepository;
import com.nv.bookingservice.service.product.SurchargeService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
public class SurchargeServiceImpl implements SurchargeService {
    @Resource
    SurchargeRepository surchargeRepository;

    @Override
    public List<Surcharge> getList(){
        try {
            return surchargeRepository.findAll();
        }catch (NVException e){
            log.error(e.getMessage(), e);
            return null;
        }
    }
}
