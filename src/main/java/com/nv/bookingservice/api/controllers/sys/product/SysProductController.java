package com.nv.bookingservice.api.controllers.sys.product;

import com.nv.bookingservice.api.forms.product.ProductForm;
import com.nv.bookingservice.api.forms.product.UpdateProductForm;
import com.nv.bookingservice.api.view.ResponseObject;
import com.nv.bookingservice.api.view.product.ProductListViewTool;
import com.nv.bookingservice.service.product.ProductService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

/**
 * @author Synh
 * @date 12/12/2025 - 8:28 AM
 * Description: Api for Product
 */
@RestController
@RequestMapping(value = "/sys/v1/booking/product")
@Tag(name = "Danh sách API cấu hình dịch vụ trên tool")
public class SysProductController {

    @Resource
    private ProductService productService;

    @PostMapping("/create")
    @PreAuthorize("hasAuthority(T(com.nv.bookingservice.infrastructure.constants.Constant$Product).CREATE)")
    public ResponseObject createProduct(@RequestBody @Valid ProductForm request) {
        return new ResponseObject(productService.createProduct(request));
    }
    @PostMapping("/update/{id}")
    public ResponseObject updateProduct(@PathVariable Long id, @RequestBody @Valid UpdateProductForm request
    ) {
        return new ResponseObject(productService.updateProduct(id, request));
    }
    @GetMapping("/detail/{id}")
    public ResponseObject getDetailProductTool(@PathVariable Long id) {
        return new ResponseObject(productService.getDetailProductTool(id));
    }
    @GetMapping("/page")
    public ResponseObject getProductList(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String createdAt,
            @RequestParam(required = false) Integer status,
            @PageableDefault(size = 10) Pageable pageable
    ) {
        Page<ProductListViewTool> page = productService.searchProductTool(keyword, createdAt, status, pageable);
        return new ResponseObject(page);
    }

    @GetMapping("/list/item")
    @PreAuthorize("hasAuthority(T(com.nv.bookingservice.infrastructure.constants.Constant$Product).PAGE)")
    public ResponseObject getProductListItem(Pageable pageable){
        return new ResponseObject(productService.listProductItemSelect(pageable));
    }
}
