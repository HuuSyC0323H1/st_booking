package com.nv.bookingservice.service.product;

import com.nv.bookingservice.api.forms.product.SurchargeCreateForm;
import com.nv.bookingservice.model.product.Surcharge;
import org.springframework.data.domain.Page;

import java.util.List;

public interface SurchargeService {
    List<Surcharge> getList();
    Surcharge create(SurchargeCreateForm form);
}
