package com.nv.bookingservice.api.controllers.api.ticket;

import com.nv.bookingservice.api.view.ResponseObject;
import com.nv.bookingservice.service.TicketLocationService;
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
 * @date 10/21/2025 - 9:36 AM
 * Description:
 */
@RestController
@AllArgsConstructor
@RequestMapping(value = "/api/v1/booking/ticket/location")
@Tag(name = "Danh sách API về vị trí địa lý")
public class TicketLocationController {
    private final TicketLocationService ticketLocationService;

    @Operation(summary = "API lấy danh sách vị trí địa lý")
    @ApiResponse(
            responseCode = "200",
            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE)
    )
    @GetMapping("/list")
    public ResponseObject getListPartnerByType(@RequestParam(value = "langCode", required = false) String langCode) {
        langCode = langCode == null ? "vi" : langCode;
        return new ResponseObject(ticketLocationService.getAll(langCode));
    }
}
