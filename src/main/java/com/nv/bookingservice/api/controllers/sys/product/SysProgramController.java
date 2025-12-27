package com.nv.bookingservice.api.controllers.sys.product;

import com.nv.bookingservice.api.forms.product.ProgramFormCreate;
import com.nv.bookingservice.api.view.ResponseObject;
import com.nv.bookingservice.service.product.ProgramService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping(value = "/sys/v1/booking/product/program")
@Tag(name = "Danh sách API cấu hình dịch vụ mở bán trên tool")
@Slf4j
public class SysProgramController {

    @Resource
    private ProgramService programService;

    @PostMapping("/create")
    @PreAuthorize("T(com.nv.bookingservice.infrastructure.constants.Constant$Product).CREATE_PRO")
    public ResponseObject createProgram(@RequestBody @Valid ProgramFormCreate request) {
        return new ResponseObject(programService.createProgram(request));
    }

    @GetMapping("/list")
    @PreAuthorize("hasAuthority(T(com.nv.bookingservice.infrastructure.constants.Constant$Product).PAGE_PRO)")
    public ResponseObject getSaleOpeningList(@RequestParam(value = "name", required = false) String name,
                                             @RequestParam(value = "code", required = false) String code,
                                             @RequestParam(value = "type", required = false) Integer serviceType,
                                             @RequestParam(value = "startDate", required = false) LocalDate startDate,
                                             @RequestParam(value = "endDate", required = false) LocalDate endDate,
                                             @RequestParam(value = "status", required = false) Integer status,
                                             @RequestParam(value = "supplier", required = false) String supplier,
                                             Pageable pageable) {
        return new ResponseObject(programService.getSaleOpenService(name, code, serviceType, startDate,endDate , status, supplier, pageable));
    }

    @GetMapping("/detail")
    @PreAuthorize("hasAuthority(T(com.nv.bookingservice.infrastructure.constants.Constant$Product).PAGE_PRO)")
    public ResponseObject getDetailOpeningSale(@RequestParam(value = "id") Integer id) {
        return new ResponseObject(programService.getSaleOpenServiceDetail(id));
    }

    @GetMapping("/list/item")
    @PreAuthorize("hasAuthority(T(com.nv.bookingservice.infrastructure.constants.Constant$Product).PAGE_PRO)")
    public ResponseObject listProgramItem(@RequestParam(value = "productId") Long id,
                                          Pageable pageable) {
        return new ResponseObject(programService.getProgramListSelect(id, pageable));
    }

    @PostMapping("/update/{id}")
    public ResponseObject updateProgram(@RequestBody @Valid ProgramFormCreate request) {
        return new ResponseObject(programService.updateProgram(request));
    }

    @PostMapping("/clone/{id}")
    @PreAuthorize(
            "hasAuthority(T(com.nv.bookingservice.infrastructure.constants.Constant$Product).PAGE_PRO) " +
                    "and hasAuthority(T(com.nv.bookingservice.infrastructure.constants.Constant$Product).CREATE_PRO) " +
                    "and hasAuthority(T(com.nv.bookingservice.infrastructure.constants.Constant$Product).EDIT_PRO)"
    )
    public ResponseObject updateProgram(@PathVariable Long id) {
        return new ResponseObject(programService.cloneProgram(id));
    }

    @GetMapping("/side-info")
    public ResponseObject getProductProgramOption(@RequestParam(value = "productId") Long productId,
                                                  @RequestParam(value = "packageIds") List<Long> packageIds) {
        return new ResponseObject(programService.getProgramOptionDetail(productId, packageIds));
    }
}
