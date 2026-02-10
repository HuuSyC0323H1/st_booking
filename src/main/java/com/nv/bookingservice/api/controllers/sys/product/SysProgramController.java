package com.nv.bookingservice.api.controllers.sys.product;

import com.nv.bookingservice.api.forms.product.CloneProgramForm;
import com.nv.bookingservice.api.forms.product.ProgramFormCreate;
import com.nv.bookingservice.api.view.ResponseObject;
import com.nv.bookingservice.service.product.ProgramService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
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
    @PreAuthorize("hasAuthority(T(com.nv.bookingservice.infrastructure.constants.Constant$Product).CREATE_PRO)")
    public ResponseObject createProgram(@RequestBody @Valid ProgramFormCreate programFormCreate, HttpServletRequest request) {
        return new ResponseObject(programService.createProgram(programFormCreate, request));
    }

    @GetMapping("/list")
    @PreAuthorize("hasAuthority(T(com.nv.bookingservice.infrastructure.constants.Constant$Product).PAGE_PRO)")
    public ResponseObject getSaleOpeningList(@RequestParam(value = "name", required = false) String name,
                                             @RequestParam(value = "code", required = false) String code,
                                             @RequestParam(value = "type", required = false) List<String> serviceType,
                                             @RequestParam(value = "startDate", required = false)
                                             @DateTimeFormat(pattern = "dd-MM-yyyy") LocalDate startDate,
                                             @RequestParam(value = "endDate", required = false)
                                             @DateTimeFormat(pattern = "dd-MM-yyyy") LocalDate endDate,
                                             @RequestParam(value = "status", required = false) List<Integer> status,
                                             Pageable pageable) {
        return new ResponseObject(programService.getSaleOpenService(name, code, serviceType, startDate, endDate, status, pageable));
    }

    @GetMapping("/detail")
    public ResponseObject getDetailOpeningSale(@RequestParam(value = "id") Long id) {
        return new ResponseObject(programService.getSaleOpenServiceDetail(id));
    }

    @GetMapping("/list/item")
    public ResponseObject listProgramItem(@RequestParam(value = "productId") Long id,
                                          Pageable pageable) {
        return new ResponseObject(programService.getProgramListSelect(id, pageable));
    }

    @PostMapping("/update")
    @PreAuthorize("hasAuthority(T(com.nv.bookingservice.infrastructure.constants.Constant$Product).EDIT_PRO)")
    public ResponseObject updateProgram(@RequestBody @Valid ProgramFormCreate programFormCreate, HttpServletRequest request) {
        return new ResponseObject(programService.updateProgram(programFormCreate, request));
    }

    @PostMapping("/clone")
    @PreAuthorize("hasAuthority(T(com.nv.bookingservice.infrastructure.constants.Constant$Product).CREATE_PRO)")
    public ResponseObject cloneProgram(@RequestBody CloneProgramForm cloneProgramForm) {
        return new ResponseObject(programService.cloneProgram(cloneProgramForm));
    }

    @GetMapping("/side-info")
    public ResponseObject getProductProgramOption(@RequestParam(value = "productId") Long productId) {
        return new ResponseObject(programService.getProgramOptionDetail(productId));
    }

    @PutMapping("/delete/{id}")
    @PreAuthorize("hasAuthority(T(com.nv.bookingservice.infrastructure.constants.Constant$Product).DELETE_PRO)")
    public ResponseObject deleteProgram(@PathVariable Long id) {
        programService.deleteProgram(id);
        return new ResponseObject(true);
    }

    @GetMapping("/package-day")
    public ResponseObject getPackageDayTime(@RequestParam(value = "programId", required = false) Long programId,
                                            @RequestParam(value = "packageId") List<Long> packageId,
                                            @RequestParam(value = "startDate", required = false) LocalDate startDate,
                                            @RequestParam(value = "endDate", required = false) LocalDate endDate) {
        return new ResponseObject(programService.getPackageDay(programId, packageId, startDate, endDate));
    }

    @GetMapping("/count-status")
    @PreAuthorize("hasAuthority(T(com.nv.bookingservice.infrastructure.constants.Constant$Product).PAGE_PRO)")
    public ResponseObject countProductStatus() {
        return new ResponseObject(programService.countProgramStatus());
    }

    @GetMapping("/clone/package-option")
    @PreAuthorize("hasAuthority(T(com.nv.bookingservice.infrastructure.constants.Constant$Product).PAGE_PRO)")
    public ResponseObject OptionPackageClone(@RequestParam(value = "programId") Long programId) {
        return new ResponseObject(programService.packageOption(programId));
    }
}
