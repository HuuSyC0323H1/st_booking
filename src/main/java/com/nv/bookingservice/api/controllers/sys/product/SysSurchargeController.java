package com.nv.bookingservice.api.controllers.sys.product;

import com.nv.bookingservice.api.view.ResponseObject;
import com.nv.bookingservice.service.product.SurchargeService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/sys/v1/booking/product/surcharge")
public class SysSurchargeController {
    @Resource
    private SurchargeService surchargeService;

    @GetMapping
    public ResponseObject getListSercharge(){
        return new ResponseObject(surchargeService.getList());
    }
}
