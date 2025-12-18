package com.nv.bookingservice.service.object.impl;

import com.nv.bookingservice.model.product.ObjectEntity;
import com.nv.bookingservice.repositories.product.ObjectEntityRepository;
import com.nv.bookingservice.service.object.ObjectEntityService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ObjectEntityServiceImpl implements ObjectEntityService {

    @Resource
    private ObjectEntityRepository objectEntityRepository;

    @Override
    public List<ObjectEntity> findAllObjectEntities() {
        return objectEntityRepository.findAll();
    }
}
