package com.nv.bookingservice.api.controllers.sys.product;

import com.nv.bookingservice.api.view.ResponseObject;
import com.nv.bookingservice.service.LocationService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/sys/v1/booking/product/location")
@Tag(name = "Danh sách API cấu hình địa điểm")
public class SysLocationController {
    @Resource
    private LocationService locationService;

    @GetMapping("/provinces")
    public ResponseObject getListProvinces(@RequestParam(value = "name", required = false) String name,
                                           Pageable pageable){
        return new ResponseObject(locationService.getProvinceList(name, pageable));
    }

    @GetMapping("/wards")
    public ResponseObject getListWards(@RequestParam(value = "name", required = false) String name,
                                           @RequestParam(value = "provinceId") Integer provinceId,
                                           Pageable pageable){
        return new ResponseObject(locationService.getWardList(name, provinceId, pageable));
    }
}
