package com.nv.bookingservice.api.controllers.api.sync;

import com.nv.bookingservice.api.view.ResponseObject;
import com.nv.bookingservice.service.LocationService;
import jakarta.annotation.Resource;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value = "/api/v1/booking/product/sync")
@AllArgsConstructor
public class SyncController {

    @Resource
    private LocationService locationService;

    @GetMapping()
    public ResponseObject syncLocationSql() {
        return new ResponseObject(locationService.syncLocationSql());
    }
}
