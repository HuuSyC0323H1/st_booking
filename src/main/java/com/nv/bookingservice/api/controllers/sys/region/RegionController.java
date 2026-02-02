package com.nv.bookingservice.api.controllers.sys.region;

import com.nv.bookingservice.api.view.ResponseObject;
import com.nv.bookingservice.api.view.region.RegionView;
import com.nv.bookingservice.service.region.RegionService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/sys/v1/booking/region")
@Tag(name = "Danh sách API các tỉnh thành phố (Của các bài viết bên sentrip)")
@RequiredArgsConstructor
public class RegionController {

    private final RegionService regionService;

    @GetMapping("")
    public ResponseObject getPageRegion(@RequestParam(required = false) String name,
                                        Pageable pageable) {
        Page<RegionView> page = regionService.getPageRegion(name, pageable);
        return new ResponseObject(page);
    }
}
