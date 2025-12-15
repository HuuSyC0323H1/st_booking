package com.nv.bookingservice.api.controllers.api.ticket;

import com.nv.bookingservice.api.view.ResponseObject;
import com.nv.bookingservice.service.TicketSiteTypeService;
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
 * @date 10/21/2025 - 4:06 PM
 * Description:
 */
@RestController
@AllArgsConstructor
@RequestMapping(value = "/api/v1/booking/ticket/site-type")
@Tag(name = "Danh sách API về loại hình khu vui chơi")
public class TicketSiteTypeController {

    private final TicketSiteTypeService ticketSiteTypeService;

    @Operation(summary = "API lấy danh sách các loại hình")
    @ApiResponse(
            responseCode = "200",
            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE)
    )
    @GetMapping("/list")
    public ResponseObject getListSiteType(@RequestParam(value = "langCode", required = false) String langCode) {
        langCode = langCode == null ? "vi" : langCode;
        return new ResponseObject(ticketSiteTypeService.getListTicketSiteType(langCode));
    }
}
