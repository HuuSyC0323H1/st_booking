package com.nv.bookingservice.service.product;

import com.nv.bookingservice.api.forms.product.CloneProgramForm;
import com.nv.bookingservice.api.forms.product.ProgramFormCreate;
import com.nv.bookingservice.api.view.product.DayConfigView;
import com.nv.bookingservice.api.view.product.ProductInfoViews;
import com.nv.bookingservice.api.view.product.ProductStatusCountView;
import com.nv.bookingservice.api.view.product.ProgramListItemSelect;
import com.nv.bookingservice.api.view.sale_services.SaleOpenViewList;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;

public interface ProgramService {
    Boolean createProgram(ProgramFormCreate programFormCreate, HttpServletRequest request);

    Page<SaleOpenViewList> getSaleOpenService(String name, String code, List<String> serviceType, LocalDate startDate, LocalDate endDate, List<Integer> status, Pageable pageable);

    ProgramFormCreate getSaleOpenServiceDetail(Long id);

    Page<ProgramListItemSelect> getProgramListSelect(Long id, Pageable pageable);

    Boolean updateProgram(@Valid ProgramFormCreate programFormCreate, HttpServletRequest request);

    Boolean cloneProgram(CloneProgramForm cloneProgramForm);

    ProductInfoViews getProgramOptionDetail(Long productId);

    void deleteProgram(Long id);

    List<String> getPackageDay(Long programId, List<Long> packageIds, LocalDate programStart, LocalDate programEnd);

    ProductStatusCountView countProgramStatus();

    Object packageOption(Long programId);
}
