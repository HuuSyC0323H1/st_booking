package com.nv.bookingservice.api.controllers.api.ticket;

import com.nv.bookingservice.api.view.ResponseObject;
import com.nv.bookingservice.service.TicketSiteService;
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
 * @date 10/21/2025 - 9:02 AM
 * Description:
 */
@RestController
@AllArgsConstructor
@RequestMapping(value = "/api/v1/booking/ticket/site")
@Tag(name = "Danh sách API về khu vui chơi")
public class TicketSiteController {
    private final TicketSiteService ticketSiteService;

    @Operation(summary = "API lấy danh sách khu vui chơi")
    @ApiResponse(
            responseCode = "200",
            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE)
    )
    @GetMapping("/search")
    public ResponseObject searchSite(@RequestParam(value = "keyword", required = false) String keyword,
                                     @RequestParam(value = "locationIds", required = false) Long[] locationIds,
                                     @RequestParam(value = "prices", required = false) Double[] prices,
                                     @RequestParam(value = "types", required = false) Long[] types,
                                     @RequestParam(value = "langCode", required = false) String langCode,
                                     @RequestParam(value = "size", defaultValue = "10") Integer size,
                                     @RequestParam(value = "page", defaultValue = "0") Integer page,
                                     @RequestParam(value = "orderBy", defaultValue = "1") Integer orderBy) {
        return new ResponseObject(ticketSiteService.search(keyword, locationIds, prices, types, langCode, size, page, orderBy));
    }

    @Operation(summary = "API lấy chi tiết khu vui chơi")
    @ApiResponse(
            responseCode = "200",
            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE)
    )
    @GetMapping("/detail")
    public ResponseObject searchSite(@RequestParam(value = "siteId") Integer siteId,
                                     @RequestParam(value = "langCode", required = false) String langCode) {
        return new ResponseObject(ticketSiteService.getDetail(siteId, langCode));
    }

    @Operation(summary = "API gợi ý tìm kiếm")
    @ApiResponse(
            responseCode = "200",
            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE)
    )
    @GetMapping("/search/suggest")
    public ResponseObject searchSite(@RequestParam String keyword,
                                     @RequestParam(value = "size", defaultValue = "10") Integer size,
                                     @RequestParam(value = "page", defaultValue = "0") Integer page) {
        return new ResponseObject(ticketSiteService.suggestSearch(keyword, page, size));
    }


}
