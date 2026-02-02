package com.nv.bookingservice.service.object.impl;

import com.nv.bookingservice.api.forms.product.ObjectEntityForm;
import com.nv.bookingservice.api.view.user.UserMerchantInfoRes;
import com.nv.bookingservice.infrastructure.constants.Constant;
import com.nv.bookingservice.infrastructure.constants.ErrorCode;
import com.nv.bookingservice.infrastructure.exception.NVException;
import com.nv.bookingservice.infrastructure.proxy.UserProxy;
import com.nv.bookingservice.model.product.ObjectEntity;
import com.nv.bookingservice.repositories.product.ObjectEntityRepository;
import com.nv.bookingservice.service.object.ObjectEntityService;
import com.nv.bookingservice.utils.SecurityUtils;
import jakarta.annotation.Resource;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

@Service
public class ObjectEntityServiceImpl implements ObjectEntityService {

    @Resource
    private ObjectEntityRepository objectEntityRepository;
    @Resource
    private UserProxy userProxy;

    @Override
    public List<ObjectEntity> findAllObjectEntities(String merchantUuid) {
        String currentUuid = SecurityUtils.getUuidKeycloak();
        Integer currentRole = SecurityUtils.getTypeRole();
        List<ObjectEntity> all =
                objectEntityRepository.findAll(
                        Sort.by(Sort.Direction.DESC, "createdAt")
                );

        if (Constant.Account.ADMIN_INTERNAL_TOUR.equals(currentRole)) {
            if (merchantUuid == null || merchantUuid.isBlank()) {
                return List.of();
            }
            return all.stream()
                    .filter(o ->
                            merchantUuid.equals(o.getCreatedBy()) || Objects.equals(currentUuid, o.getCreatedBy())
                    )
                    .toList();
        }
        return all.stream()
                .filter(o -> {
                    String createdBy = o.getCreatedBy();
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
    public ObjectEntity create(ObjectEntityForm form) {
        String uuidAccount = SecurityUtils.getUuidKeycloak();
        Integer typeRole = SecurityUtils.getTypeRole();
        String name = form.getName() == null ? null : form.getName().trim();
        if (name == null || name.length() > 200) {
            throw new NVException(ErrorCode.OBJECT_NAME_TOO_LONG);
        }
        String regex = "^(?=.*[A-Za-z0-9À-ỹ]).+$";
        if (!name.matches(regex)) {
            throw new NVException(ErrorCode.OBJECT_NAME_INVALID_FORMAT);
        }
        String normalizedNewName = normalizeName(name);
        if (Constant.Account.ADMIN_INTERNAL_TOUR.equals(typeRole)) {

            boolean existed = objectEntityRepository.findAll()
                    .stream()
                    .anyMatch(o ->
                            normalizeName(o.getName()).equals(normalizedNewName)
                    );

            if (existed) {
                throw new NVException(ErrorCode.OBJECT_NAME_EXISTED);
            }

        }
        else {
            boolean existedAdmin = objectEntityRepository.findAll()
                    .stream()
                    .filter(o -> {
                        String createdBy = o.getCreatedBy();
                        if (createdBy == null) return false;

                        UserMerchantInfoRes creator =
                                userProxy.getUserByUuid(createdBy);

                        return Constant.Account.ADMIN_INTERNAL_TOUR
                                .equals(creator.getTypeRole());
                    })
                    .anyMatch(o ->
                            normalizeName(o.getName()).equals(normalizedNewName)
                    );

            if (existedAdmin) {
                throw new NVException(ErrorCode.OBJECT_NAME_EXISTED);
            }
            boolean existedSelf = objectEntityRepository.findByCreatedBy(uuidAccount)
                    .stream()
                    .anyMatch(o ->
                            normalizeName(o.getName()).equals(normalizedNewName)
                    );

            if (existedSelf) {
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

    private String normalizeName(String name) {
        return name
                .trim()
                .replaceAll("\\s+", "")
                .toLowerCase();
    }
}
