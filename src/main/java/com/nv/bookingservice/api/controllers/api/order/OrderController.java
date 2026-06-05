package com.nv.bookingservice.api.controllers.api.order;

import com.nv.bookingservice.api.forms.CancelOrderForm;
import com.nv.bookingservice.api.forms.RefundRequestForm;
import com.nv.bookingservice.api.view.ResponseObject;
import com.nv.bookingservice.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author Tieppv
 * @date 10/22/2025 - 10:23 AM
 * Description:
 */
@RestController("apiOrderController")
@AllArgsConstructor
@RequestMapping(value = "/api/v1/booking/order")
@Tag(name = "Danh sách API quản lý đơn hàng của user")
public class OrderController {
    private final OrderService orderService;

    @Operation(summary = "API lấy danh sách đơn hàng.")
    @ApiResponse(
            responseCode = "200",
            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE)
    )
    @GetMapping("/search")
    public ResponseObject search(@RequestParam(value = "orderName", required = false) String orderName,
                                 @RequestParam(value = "orderStatus", required = false) List<String> orderStatus,
                                 @RequestParam(value = "orderType", required = false) String orderType,
                                 @RequestParam(value = "langCode", required = false) String langCode,
                                 @RequestParam(value = "page", defaultValue = "0") Integer page,
                                 @RequestParam(value = "size", defaultValue = "20") Integer size) {
        return new ResponseObject(orderService.search(orderName, orderStatus, orderType, langCode, page, size));
    }

    @Operation(summary = "API xem chi tiết đơn hàng.")
    @ApiResponse(
            responseCode = "200",
            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE)
    )
    @GetMapping("/detail")
    public ResponseObject getDetail(@Parameter(description = "Danh sách mã đơn hàng", example = "1776740036290Np") @RequestParam(value = "orderCode") String orderCode,
                                    @RequestParam(value = "langCode", required = false, defaultValue = "vi") String langCode) {
        return new ResponseObject(orderService.getDetail(orderCode, langCode));
    }

    @Operation(summary = "API xem chi tiết danh sách đơn hàng.")
    @ApiResponse(
            responseCode = "200",
            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE)
    )
    @GetMapping("/detail-list")
    public ResponseObject getListDetail(@Parameter(description = "Danh sách mã đơn hàng", example = "1776740036290Np") @RequestParam(value = "orderCode") String orderCode,
                                    @RequestParam(value = "langCode", required = false, defaultValue = "vi") String langCode) {
        return new ResponseObject(orderService.getListDetail(orderCode, langCode));
    }

    @Operation(summary = "API xem thông tin thanh toán.")
    @ApiResponse(
            responseCode = "200",
            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE)
    )
    @GetMapping("/payment-info")
    public ResponseObject getPaymentInfo(@RequestParam(value = "orderCode") String orderCode,
                                    @RequestParam(value = "langCode", required = false) String langCode) {
        langCode = langCode == null ? "vi" : langCode;
        return new ResponseObject(orderService.getPaymentInfo(orderCode, langCode));
    }

    @Operation(summary = "API thanh toán lại.")
    @ApiResponse(
            responseCode = "200",
            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE)
    )
    @GetMapping("/payment-again")
    public ResponseObject paymentAgain(@RequestParam(value = "orderCode") String orderCode,
                                         @RequestParam(value = "langCode", required = false) String langCode) {
        langCode = langCode == null ? "vi" : langCode;
        return new ResponseObject(orderService.paymentAgain(orderCode, langCode));
    }

    @Operation(summary = "API huỷ đơn hàng.")
    @ApiResponse(
            responseCode = "200",
            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE)
    )
    @PostMapping("/cancel")
    public ResponseObject cancel(@RequestBody CancelOrderForm cancelOrderForm) {
        return new ResponseObject(orderService.cancelOrder(cancelOrderForm.getOrderCode(),
                cancelOrderForm.getReason(), cancelOrderForm.getLangCode()));
    }

    @Operation(summary = "API tao yeu cau hoan tien")
    @ApiResponse(
            responseCode = "200",
            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE)
    )
    @PostMapping("/create-refund")
    public ResponseObject createRefund(@RequestBody RefundRequestForm refundRequestForm) {
        return new ResponseObject(orderService.createRefundRequest(refundRequestForm));
    }
}
