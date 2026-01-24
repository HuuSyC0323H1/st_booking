package com.nv.bookingservice.api.controllers.sys.product;

import com.nv.bookingservice.api.forms.product.SurchargeCreateForm;
import com.nv.bookingservice.api.view.ResponseObject;
import com.nv.bookingservice.service.product.SurchargeService;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/sys/v1/booking/product/surcharge")
public class SysSurchargeController {
    @Resource
    private SurchargeService surchargeService;

    @GetMapping
    public ResponseObject getListSurcharge(
            @PageableDefault(page = 0, size = 999, sort = "createdAt", direction = Sort.Direction.DESC)
            Pageable pageable) {
        return new ResponseObject(surchargeService.getList(pageable));
    }

    @PostMapping("/create")
    public ResponseObject createSurcharge(@Valid @RequestBody SurchargeCreateForm form) {
        return new ResponseObject(surchargeService.create(form));
    }
}
