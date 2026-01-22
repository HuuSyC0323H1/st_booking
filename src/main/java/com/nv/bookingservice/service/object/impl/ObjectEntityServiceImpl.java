package com.nv.bookingservice.service.object.impl;

import com.nv.bookingservice.api.forms.product.ObjectEntityForm;
import com.nv.bookingservice.infrastructure.constants.Constant;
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
import java.util.Objects;

@Service
public class ObjectEntityServiceImpl implements ObjectEntityService {

    @Resource
    private ObjectEntityRepository objectEntityRepository;

    @Override
    public List<ObjectEntity> findAllObjectEntities() {
        Integer typeRole = SecurityUtils.getTypeRole();
        if (Constant.Account.ADMIN_INTERNAL_TOUR.equals(typeRole)) {
            return objectEntityRepository.findAll();
        }
        String uuid = SecurityUtils.getUuidKeycloak();
        return objectEntityRepository.findByCodeAndCreatedBy("ADULT", uuid);
    }

    @Override
    public ObjectEntity create(ObjectEntityForm form) {
        String uuidAccount = SecurityUtils.getUuidKeycloak();
        Integer typeRole = SecurityUtils.getTypeRole();
        String name = form.getName() == null ? null : form.getName().trim();
        if (Objects.requireNonNull(name).length() > 200) {
            throw new NVException(ErrorCode.OBJECT_NAME_TOO_LONG);
        }
        String regex = "^(?=.*[A-Za-z0-9À-ỹ])[A-Za-z0-9À-ỹ\\s]+$";
        if (!name.matches(regex)) {
            throw new NVException(ErrorCode.OBJECT_NAME_INVALID_FORMAT);
        }
        if ("người lớn".equalsIgnoreCase(name)
                || Constant.Account.ADMIN_INTERNAL_TOUR.equals(typeRole)) {

            if (objectEntityRepository.existsByNameIgnoreCase(name)) {
                throw new NVException(ErrorCode.OBJECT_NAME_EXISTED);
            }
        } else {
            if (objectEntityRepository.existsByNameIgnoreCaseAndCreatedBy(name, uuidAccount)) {
                throw new NVException(ErrorCode.OBJECT_NAME_EXISTED);
            }
        }
        ObjectEntity objectEntity = ObjectEntity.builder()
                .name(name)
                .code(form.getCode())
                .description(form.getDescription())
                .createdAt(LocalDateTime.now())
                .createdBy(uuidAccount)
                .build();

        return objectEntityRepository.save(objectEntity);
    }
}
