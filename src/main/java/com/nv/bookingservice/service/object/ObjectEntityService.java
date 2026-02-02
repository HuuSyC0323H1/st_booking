package com.nv.bookingservice.service.object;

import com.nv.bookingservice.api.forms.product.ObjectEntityForm;
import com.nv.bookingservice.model.product.ObjectEntity;

import java.util.List;

public interface ObjectEntityService {
    List<ObjectEntity> findAllObjectEntities(String merchantUuid);

    ObjectEntity create(ObjectEntityForm form);
}
