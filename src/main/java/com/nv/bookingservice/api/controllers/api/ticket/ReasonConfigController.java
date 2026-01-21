package com.nv.bookingservice.api.controllers.api.ticket;
import com.nv.bookingservice.api.view.ReasonConfigView;
import com.nv.bookingservice.service.ReasonConfigService;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;
@AllArgsConstructor
@RequestMapping("/api/v1/booking/reason")
@RestController
public class ReasonConfigController {
    private final ReasonConfigService reasonConfigService;

    @GetMapping
    public List<ReasonConfigView> getAllReasons() {
        return reasonConfigService.getAll();
    }

}
