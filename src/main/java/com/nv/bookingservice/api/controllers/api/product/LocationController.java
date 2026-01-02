package com.nv.bookingservice.api.controllers.api.product;

import com.nv.bookingservice.api.view.ResponseObject;
import com.nv.bookingservice.service.LocationService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/booking/product/location")
@Tag(name = "Danh sách API địa điểm")
public class LocationController {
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

    @GetMapping("/inspiration")
    public ResponseObject getInspireLocation(@RequestParam(value = "address", required = false) String address){
        return new ResponseObject(locationService.getInpirationLocation(address));
    }

    @GetMapping("/region")
    public ResponseObject getAllRegion(@RequestParam(value = "name", required = false) String langCode){
        if (StringUtils.isBlank(langCode)) langCode = "vi";
        return new ResponseObject(locationService.getAllRegion(langCode));
    }
}
