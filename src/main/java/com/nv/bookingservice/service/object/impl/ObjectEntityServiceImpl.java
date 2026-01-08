package com.nv.bookingservice.service.object.impl;

import com.nv.bookingservice.api.forms.product.ObjectEntityForm;
import com.nv.bookingservice.infrastructure.constants.ErrorCode;
import com.nv.bookingservice.infrastructure.exception.NVException;
import com.nv.bookingservice.model.product.ObjectEntity;
import com.nv.bookingservice.repositories.product.ObjectEntityRepository;
import com.nv.bookingservice.service.object.ObjectEntityService;
import com.nv.bookingservice.utils.SecurityUtils;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ObjectEntityServiceImpl implements ObjectEntityService {

    @Resource
    private ObjectEntityRepository objectEntityRepository;

    @Override
    public List<ObjectEntity> findAllObjectEntities() {
        String uuid = SecurityUtils.getUuidKeycloak();
        return objectEntityRepository.findByCodeAndCreatedBy("ADULT", uuid);
    }

    @Override
    public ObjectEntity create(ObjectEntityForm form) {
        String uuidAccount = SecurityUtils.getUuidKeycloak();
        boolean existed = objectEntityRepository.existsByNameAndDescriptionAndCreatedBy(form.getName(), form.getDescription(), uuidAccount);
        if (existed) {
            throw new NVException(ErrorCode.OBJECT_NAME_DESCRIPTION_EXISTED);
        }
        ObjectEntity objectEntity = ObjectEntity.builder()
                .name(form.getName())
                .code(form.getCode())
                .description(form.getDescription())
                .createdAt(LocalDateTime.now())
                .createdBy(uuidAccount)
                .build();
        return objectEntityRepository.save(objectEntity);
    }
}
