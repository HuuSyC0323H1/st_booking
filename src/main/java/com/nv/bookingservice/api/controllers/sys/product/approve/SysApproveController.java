package com.nv.bookingservice.api.controllers.sys.product.approve;

import com.nv.bookingservice.api.forms.product.ApproveForm;
import com.nv.bookingservice.api.forms.product.ProgramAdminApproveForm;
import com.nv.bookingservice.api.view.ResponseObject;
import com.nv.bookingservice.service.product.PackageProgramService;
import com.nv.bookingservice.service.product.ProductService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * @author Synh
 * @date 12/12/2025 - 8:28 AM
 * Description: Api for Product
 */
@RestController
@RequestMapping(value = "/sys/v1/booking/product")
@Tag(name = "Danh sách API cấu hình phê duyệt dịch vụ và dịch vụ mở bán trên tool")
public class SysApproveController {

    @Resource
    private ProductService productService;

    @Resource
    private PackageProgramService programService;

    @PostMapping("/approve-product")
    @PreAuthorize("hasAnyAuthority(T(com.nv.bookingservice.infrastructure.constants.Constant$Product$Admin_sys).APPROVAL_PRODUCT)")
    public ResponseObject approveProduct(@RequestBody @Valid ApproveForm request) {
        return new ResponseObject(productService.approveProduct(request));
    }

    @PostMapping("/approve-program")
    @PreAuthorize("hasAnyAuthority(T(com.nv.bookingservice.infrastructure.constants.Constant$Product$Admin_sys).APPROVAL_PROGRAM)")
    public ResponseObject approveProgram(@RequestBody @Valid ApproveForm request) {
        return new ResponseObject(programService.approveProgram(request));
    }

    @PostMapping("/submit-approve-program")
    @PreAuthorize("hasAnyAuthority(T(com.nv.bookingservice.infrastructure.constants.Constant$Product$Admin_sys).APPROVAL_PROGRAM)")
    public ResponseObject openSale(@RequestBody @Valid ProgramAdminApproveForm request){
        return new ResponseObject(programService.openSale(request));
    }

    @PostMapping("/verify")
    public ResponseObject openSale(@RequestParam(value = "id") Integer id){
        return new ResponseObject(programService.verifyopenSale(id));
    }

    @PostMapping("/stop-program")
    @PreAuthorize("hasAuthority(T(com.nv.bookingservice.infrastructure.constants.Constant$Product).PAGE_PRO) " +
            "and hasAuthority(T(com.nv.bookingservice.infrastructure.constants.Constant$Product).EDIT_PRO)")
    public ResponseObject stopProgram(@RequestBody @Valid ApproveForm request) {
        return new ResponseObject(programService.stopProgram(request));
    }
}
