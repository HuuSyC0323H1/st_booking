package com.nv.bookingservice.api.controllers.sys.order;

import com.nv.bookingservice.api.view.ReasonConfigView;
import com.nv.bookingservice.service.ReasonConfigService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/sys/v1/booking/reason")
@Tag(name = "Danh sách lí do huỷ đơn hàng")
@RequiredArgsConstructor
public class SysReasonConfigController {

    private final ReasonConfigService reasonConfigService;

    @GetMapping
    public List<ReasonConfigView> getAllReasons() {
        return reasonConfigService.getAll();
    }
}
