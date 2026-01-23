package com.nv.bookingservice.service.product;

import com.nv.bookingservice.api.forms.product.SurchargeCreateForm;
import com.nv.bookingservice.model.product.Surcharge;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;


public interface SurchargeService {
    Page<Surcharge> getList(Pageable pageable);
    Surcharge create(SurchargeCreateForm form);
}
