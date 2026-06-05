package com.nv.bookingservice.api.controllers.sys.product;

import com.nv.bookingservice.api.forms.product.ProductForm;
import com.nv.bookingservice.api.forms.product.UpdateProductForm;
import com.nv.bookingservice.api.view.ResponseObject;
import com.nv.bookingservice.api.view.product.ProductListViewTool;
import com.nv.bookingservice.infrastructure.constants.ProductStatus;
import com.nv.bookingservice.service.product.ProductService;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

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
    public ResponseObject createProduct(@RequestBody ProductForm request, HttpServletRequest httpServletRequest) {
        return new ResponseObject(productService.createProduct(request, httpServletRequest));
    }
    @PostMapping("/update/{id}")
    @PreAuthorize("hasAuthority(T(com.nv.bookingservice.infrastructure.constants.Constant$Product).EDIT)")
    public ResponseObject updateProduct(@PathVariable Long id, @RequestBody @Valid UpdateProductForm request, HttpServletRequest httpServletRequest) {
        return new ResponseObject(productService.updateProduct(id, request, httpServletRequest));
    }
    @GetMapping("/detail/{id}")
    @PreAuthorize("hasAuthority(T(com.nv.bookingservice.infrastructure.constants.Constant$Product).PAGE)")
    public ResponseObject getDetailProductTool(@PathVariable Long id) {
        return new ResponseObject(productService.getDetailProductTool(id));
    }
    @GetMapping("/page")
    @PreAuthorize("hasAuthority(T(com.nv.bookingservice.infrastructure.constants.Constant$Product).PAGE)")
    public ResponseObject getProductList(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(required = false) List<Integer> status,
            @RequestParam(required = false) List<String> code,
            @RequestParam(required = false) String type,
            @PageableDefault() Pageable pageable) {
        Page<ProductListViewTool> page =
                productService.searchProductTool(keyword, startDate, endDate, status, code, type, pageable);
        return new ResponseObject(page);
    }
    @GetMapping("/count-status")
    @PreAuthorize("hasAuthority(T(com.nv.bookingservice.infrastructure.constants.Constant$Product).PAGE)")
    public ResponseObject countProductStatus(
            @RequestParam(required = false) String type
    ) {
        return new ResponseObject(productService.countProductStatus(type));
    }
    @GetMapping("/list/productType/by-creator")
    @PreAuthorize("hasAuthority(T(com.nv.bookingservice.infrastructure.constants.Constant$Product).PAGE)")
    public ResponseObject getProductTypeListByCreator(
            @RequestParam(required = false) String type,
            @PageableDefault() Pageable pageable) {
        return new ResponseObject(productService.listProductTypeByCreator(type, pageable));
    }

    @GetMapping("/list/item")
    @PreAuthorize("hasAuthority(T(com.nv.bookingservice.infrastructure.constants.Constant$Product).PAGE)")
    public ResponseObject getProductListItem(@RequestParam(required = false) String name,
                                             @RequestParam(required = false) Long type,
                                             HttpServletRequest header,
                                             Pageable pageable){
        return new ResponseObject(productService.listProductItemSelect(header, name,type, pageable));
    }
    @GetMapping("/list/productType")
    public ResponseObject getProductTypeList(
            @RequestParam(required = false) String type,
            @PageableDefault() Pageable pageable
    ) {
        return new ResponseObject(productService.listProductType(type, pageable));
    }

    @GetMapping("/list/status")
    @PreAuthorize("hasAuthority(T(com.nv.bookingservice.infrastructure.constants.Constant$Product).PAGE)")
    public ResponseObject getProductStatus() {
        return new ResponseObject(Arrays.stream(ProductStatus.values()).map(s -> Map.of(
                                "status", s.getStatus(),
                                "name", s.getLabel()
                        )).toList()
        );
    }
    @PostMapping("/toggle-hide/{id}")
    @PreAuthorize(
            "hasAuthority(T(com.nv.bookingservice.infrastructure.constants.Constant$Product).PAGE) " +
            "and hasAuthority(T(com.nv.bookingservice.infrastructure.constants.Constant$Product).EDIT)"
    )
    public ResponseObject toggleHideProduct(@PathVariable Long id) {
        return new ResponseObject(productService.toggleHide(id));
    }

    @PostMapping("/toggle-hide-package/{id}")
    @PreAuthorize(
            "hasAuthority(T(com.nv.bookingservice.infrastructure.constants.Constant$Product).PAGE) " +
                    "and hasAuthority(T(com.nv.bookingservice.infrastructure.constants.Constant$Product).EDIT)"
    )
    public ResponseObject toggleHideProductPackage(@PathVariable Long id) {
        return new ResponseObject(productService.toggleHidePackage(id));
    }

    @GetMapping("/listProductPackage")
    public ResponseObject getListPackage(@RequestParam("productId") Long productId) {
        return new ResponseObject(
                productService.getListPackageByProduct(productId)
        );
    }


    @PostMapping("/delete/{id}")
    @PreAuthorize("hasAuthority(T(com.nv.bookingservice.infrastructure.constants.Constant$Product).PAGE) " +
            "and hasAuthority(T(com.nv.bookingservice.infrastructure.constants.Constant$Product).DELETE)")
    public ResponseObject deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
        return new ResponseObject(true);
    }

    @PostMapping("/find-price-location")
    public ResponseObject deleteProduct(@RequestBody @NotEmpty List<String> contentIds) {
        return new ResponseObject(productService.findPriceLocation(contentIds));
    }
    @GetMapping("/detail-info")
    public ResponseObject getDetailInfoProduct(@RequestParam Long id) {
        return new ResponseObject(productService.getDetailInfoProduct(id));
    }

    @GetMapping("/package-list")
    public ResponseObject getPackageListByKeyword(@Parameter(description = "Tên gói dịch vụ", example = "Gói vui chơi + ăn uống")  @RequestParam("keyword") String keyword,
                                                  Pageable pageable) {
        return new ResponseObject(
                productService.getPackageListByKeyword(keyword, pageable)
        );
    }
}
