package com.nv.bookingservice.api.controllers.api.ticket;

import com.nv.bookingservice.api.view.ResponseObject;
import com.nv.bookingservice.service.PartnerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author Tieppv
 * @date 8/8/2025 - 10:54 AM
 * Description:
 */
@RestController
@AllArgsConstructor
@RequestMapping(value = "/api/v1/booking/partner")
@Tag(name = "Danh sách API về tích hợp đối tác")
public class PartnerController {
    private final PartnerService partnerService;

    @Operation(summary = "API lấy danh sách các đối tác đang hoạt động")
    @ApiResponse(
            responseCode = "200",
            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE)
    )
    @GetMapping("/active")
    public ResponseObject getListPartnerByType(@RequestParam(value = "type", defaultValue = "hotel") String type) {
        return new ResponseObject(partnerService.getListPartnerActive(type));
    }
}
