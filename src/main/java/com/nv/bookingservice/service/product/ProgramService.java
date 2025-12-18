package com.nv.bookingservice.service.product;

import com.nv.bookingservice.api.forms.product.ProgramAdminApproveForm;
import com.nv.bookingservice.api.forms.product.ProgramFormCreate;
import com.nv.bookingservice.api.view.sale_services.SaleOpenDetail;
import com.nv.bookingservice.api.view.sale_services.SaleOpenViewList;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Date;

public interface ProgramService {
    Boolean createProgram(@Valid ProgramFormCreate request);

    Page<SaleOpenViewList> getSaleOpenService(String name, String code, Integer serviceType, LocalDate publishDate, Integer status, String supplier, Pageable pageable);

    SaleOpenDetail getSaleOpenServiceDetail(Integer id);

    ProgramAdminApproveForm openSale(ProgramAdminApproveForm request);
}
