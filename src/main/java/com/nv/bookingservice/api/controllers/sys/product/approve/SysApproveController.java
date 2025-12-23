package com.nv.bookingservice.api.controllers.sys.product.approve;

import com.nv.bookingservice.api.forms.product.ApproveForm;
import com.nv.bookingservice.api.forms.product.ProductPackageProgramForm;
import com.nv.bookingservice.api.forms.product.ProgramAdminApproveForm;
import com.nv.bookingservice.api.view.ResponseObject;
import com.nv.bookingservice.service.product.PackageProgramService;
import com.nv.bookingservice.service.product.ProductService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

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
    @PreAuthorize("hasAnyAuthority(T(com.nv.bookingservice.infrastructure.constants.Constant$Product$Admin_sys).APPROVAL)")
    public ResponseObject approveProduct(@RequestBody @Valid ApproveForm request) {
        return new ResponseObject(productService.approveProduct(request));
    }

    @PostMapping("/approve-program")
    @PreAuthorize("hasAnyAuthority(T(com.nv.bookingservice.infrastructure.constants.Constant$Product$Admin_sys).APPROVAL)")
    public ResponseObject approveProgram(@RequestBody @Valid ApproveForm request) {
        return new ResponseObject(programService.approveProgram(request));
    }

    @PostMapping("/approve-program/update")
    @PreAuthorize("hasAnyAuthority(T(com.nv.bookingservice.infrastructure.constants.Constant$Product$Admin_sys).APPROVAL " +
            "&& T(com.nv.bookingservice.infrastructure.constants.Constant$Product).EDIT_PRO)")
    public ResponseObject approveUpdateProgram(@RequestBody @Valid List<ProductPackageProgramForm> request) {
        return new ResponseObject(programService.approveUpdateProgram(request));
    }
    @PostMapping("/approve")
    public ResponseObject openSale(@RequestBody @Valid ProgramAdminApproveForm request){
        return new ResponseObject(programService.openSale(request));
    }

    @PostMapping("/verify")
    public ResponseObject openSale(@RequestParam(value = "id") Integer id){
        return new ResponseObject(programService.verifyopenSale(id));
    }
}
