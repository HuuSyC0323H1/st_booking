package com.nv.bookingservice.api.controllers.sys.product;

import com.nv.bookingservice.api.forms.product.ProductForm;
import com.nv.bookingservice.api.view.ResponseObject;
import com.nv.bookingservice.infrastructure.constants.Constant;
import com.nv.bookingservice.service.product.ProductService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author Synh
 * @date 12/12/2025 - 8:28 AM
 * Description: Api for Product
 */
@RestController
@RequestMapping(value = "/sys/v1/booking/product")
@Tag(name = "Danh sách API cấu hình product trên tool")
public class SysProductController {

    @Resource
    private ProductService productService;

    @PostMapping("/create")
    @PreAuthorize("hasAnyAuthority('" + "ROLE_" + Constant.Merchant.MERCHANT + "')")
    public ResponseObject createProduct(@RequestBody @Valid ProductForm request) {
        return new ResponseObject(productService.createProduct(request));
    }
}
