package com.nv.bookingservice.api.controllers.sys.product;

import com.nv.bookingservice.api.view.ResponseObject;
import com.nv.bookingservice.service.product.ProductTypePolicyService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value = "/sys/v1/booking/product/product-type-policy")
@Tag(name = "Danh sách API cấu hình loại chính sách dịch vụ trên tool")
public class SysProductTypePolicyController {

    @Resource
    private ProductTypePolicyService productTypePolicyService;

    @GetMapping("")
    @PreAuthorize(
            "hasAuthority('ROLE_' + T(com.nv.bookingservice.infrastructure.constants.Constant$Merchant).MERCHANT) " +
                    "|| hasAuthority('ROLE_' + T(com.nv.bookingservice.infrastructure.constants.Constant$Admin_sys).ADMIN) "
    )
    public ResponseObject findAllProductTypes(@RequestParam(required = false) Long id) {
        return new ResponseObject(productTypePolicyService.getProductTypePolicies(id));
    }
}
