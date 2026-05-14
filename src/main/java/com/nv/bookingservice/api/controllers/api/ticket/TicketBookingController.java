package com.nv.bookingservice.api.controllers.api.ticket;

import com.nv.bookingservice.api.forms.CancelOrderForm;
import com.nv.bookingservice.api.forms.ticket.AddTicketCartForm;
import com.nv.bookingservice.api.forms.ticket.CreateBookingForm;
import com.nv.bookingservice.api.view.ResponseObject;
import com.nv.bookingservice.infrastructure.ezcloud.payload.request.HandleResultRequest;
import com.nv.bookingservice.infrastructure.ezcloud.payload.response.EzCloudResponse;
import com.nv.bookingservice.service.TicketBookingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

/**
 * @author Tieppv
 * @date 10/22/2025 - 4:10 AM
 * Description:
 */
@RestController
@RequiredArgsConstructor
@RequestMapping(value = "/api/v1/booking/ticket")
@Tag(name = "Danh sách API về tạo đơn mua vé khu vui chơi")
@Slf4j
public class TicketBookingController {
    private final TicketBookingService ticketBookingService;

    @Value("${ezcloud.webhook.key}")
    private String webhookKey;

    @Operation(summary = "API Lấy danh sách các phương thức thanh toán.")
    @ApiResponse(
            responseCode = "200",
            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE)
    )
    @GetMapping("/payment-method")
    public ResponseObject getPaymentMethod(@RequestParam(value = "langCode", required = false) String langCode) {
        return new ResponseObject(ticketBookingService.getPaymentMethods(langCode));
    }

    @Operation(summary = "API tạo đơn mua vé.")
    @ApiResponse(
            responseCode = "200",
            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE)
    )
    @PostMapping("/create-booking")
    public ResponseObject createBooking(@RequestBody @Valid CreateBookingForm form, HttpServletRequest request) {
        return new ResponseObject(ticketBookingService.createBooking(form, false, request));
    }

    @Operation(summary = "API tạo lại mã thanh toán")
    @PostMapping("/payments/regenerate-code/{orderCode}")
    public ResponseObject regeneratePaymentCode(@RequestBody @Valid CreateBookingForm form, @PathVariable String orderCode) {
        return new ResponseObject(ticketBookingService.regeneratePaymentCode(form, orderCode));
    }

    @Operation(summary = "API xem chi tiết đơn mua vé.")
    @ApiResponse(
            responseCode = "200",
            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE)
    )
    @GetMapping("/detail-booking/{code}")
    public ResponseObject getDetail(@PathVariable(value = "code") String code,
                                    @RequestParam(value = "langCode", required = false) String langCode) {
        langCode = StringUtils.defaultIfBlank(langCode, "vi");
        return new ResponseObject(ticketBookingService.getDetail(code, langCode));
    }

    //API WEBHOOK
    @PostMapping("/webhooks")
    public EzCloudResponse handleResult(@RequestBody HandleResultRequest request, HttpServletRequest httpRequest) {
        log.info("Handle EZ Cloud Webhook : {}", request);
        String headerAuth = httpRequest.getHeader("Authorization");

        if (headerAuth == null || !headerAuth.startsWith("Basic ")) {
            log.error("Missing Authorization header");
            return new EzCloudResponse(401, null, "Unauthorized");
        }

        String token = headerAuth.substring(6).trim();
        if (!webhookKey.equals(token)) {
            log.error("Invalid token Partner: {}", token);
            return new EzCloudResponse(401, null, "Unauthorized");
        }

        ticketBookingService.handleResult(request);

        return new EzCloudResponse(0, null, "SUCCESS");
    }

    @Operation(summary = "API thêm đơn mua vé vào giỏ hàng")
    @ApiResponse(
            responseCode = "200",
            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE)
    )
    @PostMapping("/add-to-cart")
    public ResponseObject addBookingToCart(@RequestBody @Valid AddTicketCartForm request, HttpServletRequest httpRequest) {
        return new ResponseObject(ticketBookingService.addToCart(request, httpRequest));
    }

    @Operation(summary = "API đặt lại dịch vụ.")
    @ApiResponse(
            responseCode = "200",
            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE)
    )
    @PostMapping("/{orderCode}/recreate")
    public ResponseObject reCreate(@PathVariable String orderCode) {
        return new ResponseObject(ticketBookingService.reCreate(orderCode));
    }




}
