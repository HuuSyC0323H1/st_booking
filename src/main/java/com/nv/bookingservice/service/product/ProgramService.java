package com.nv.bookingservice.service.product;

import com.nv.bookingservice.api.forms.product.ProgramFormCreate;
import com.nv.bookingservice.api.view.sale_services.SaleOpenViewList;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Date;

public interface ProgramService {
    Boolean createProgram(@Valid ProgramFormCreate request);

    Page<SaleOpenViewList> getSaleOpenService(String name, String code, String serviceType, Date publishDate, Integer status, String supplier, Pageable pageable);
}
