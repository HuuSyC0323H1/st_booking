package com.nv.bookingservice.service.product;
import com.nv.bookingservice.api.forms.product.SurchargeCreateForm;
import com.nv.bookingservice.model.product.Surcharge;
import java.util.List;

public interface SurchargeService {
    List<Surcharge> getList(String merchantUuid);
    Surcharge create(SurchargeCreateForm form);
}
