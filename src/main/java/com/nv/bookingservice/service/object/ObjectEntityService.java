package com.nv.bookingservice.service.object;

import com.nv.bookingservice.api.forms.product.ObjectEntityForm;
import com.nv.bookingservice.model.product.ObjectEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ObjectEntityService {
    Page<ObjectEntity> findAllObjectEntities(Pageable pageable);

    ObjectEntity create(ObjectEntityForm form);
}
