package com.nv.bookingservice.api.controllers.api.ticket;

import com.nv.bookingservice.api.view.ResponseObject;
import com.nv.bookingservice.service.TicketService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author Tieppv
 * @date 10/21/2025 - 8:54 AM
 * Description:
 */
@RestController
@AllArgsConstructor
@RequestMapping(value = "/api/v1/booking/ticket")
@Tag(name = "Danh sách API về vé khu vui chơi")
public class TicketController {
    private final TicketService ticketService;

    @Operation(summary = "API Trả ra thông tin chi tiết các loại vé có thể bán của khu vui chơi.")
    @ApiResponse(
            responseCode = "200",
            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE)
    )
    @GetMapping("/search")
    public ResponseObject searchTicket(@RequestParam(value = "siteId") Integer siteId,
                                       @RequestParam(value = "langCode", required = false) String langCode,
                                       @RequestParam
                                       @Pattern(regexp = "^\\d{4}-\\d{2}-\\d{2}$", message = "Format must be yyyy-MM-dd")
                                       String checkInDate) {
        return new ResponseObject(ticketService.searchTicketBySite(siteId, checkInDate, langCode));
    }

    @Operation(summary = "API Cho phép xem những vé đã xuất theo đơn hàng dưới dạng mặt vé HTML.")
    @ApiResponse(
            responseCode = "200",
            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE)
    )
    @GetMapping("/view")
    public ResponseObject viewTicket(@RequestParam(value = "bookingCode") String bookingCode,
                                     @RequestParam(value = "hashCode") String hashCode,
                                     @RequestParam(value = "langCode", required = false) String langCode) {
        return new ResponseObject(ticketService.viewTicket(bookingCode, hashCode, langCode));
    }
}
