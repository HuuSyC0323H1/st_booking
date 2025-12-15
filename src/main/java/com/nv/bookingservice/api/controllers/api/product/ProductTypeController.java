package com.nv.bookingservice.api.controllers.api.product;

import com.nv.bookingservice.api.view.ResponseObject;
import com.nv.bookingservice.service.product.ProductTypeService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value = "/api/v1/booking/product/product-type")
@Tag(name = "Danh sách API loại product")
public class ProductTypeController {

    @Resource
    private ProductTypeService productTypeService;

    @GetMapping("")
    public ResponseObject findAllProductTypes() {
        return new ResponseObject(productTypeService.getProductTypes());
    }
}
