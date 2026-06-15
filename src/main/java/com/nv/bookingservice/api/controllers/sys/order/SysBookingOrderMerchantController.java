package com.nv.bookingservice.api.controllers.sys.order;

import com.nv.bookingservice.api.forms.order.BookingOrderMerchantConfirmForm;
import com.nv.bookingservice.api.forms.order.ExportForm;
import com.nv.bookingservice.api.view.ResponseObject;
import com.nv.bookingservice.api.view.order.BookingOrderItemView;
import com.nv.bookingservice.api.view.order.BookingOrderMerchantPageView;
import com.nv.bookingservice.api.view.order.BookingOrderMerchantView;
import com.nv.bookingservice.infrastructure.exception.ResourceNotFound;
import com.nv.bookingservice.service.order.SysBookingOrderMerchantService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/sys/v1/booking/product/order/merchant")
@Tag(name = "Danh sách API thanh toán nhà bán")
@RequiredArgsConstructor
public class SysBookingOrderMerchantController {

    private final SysBookingOrderMerchantService sysBookingOrderMerchantService;

    @GetMapping("/search")
    @PreAuthorize("hasAuthority(T(com.nv.bookingservice.infrastructure.constants.Constant$BookingOrderMerchantManagement).PAGE_PAYMENT_MERCHANT)")
    public ResponseObject searchBookingOrderMerchant(@Parameter(description = "Mã ?") @RequestParam(required = false) String code,
                                                     @Parameter(description = "Mã giao dịch") @RequestParam(required = false) String transactionCode,
                                                     @Parameter(description = "Ngày bắt đầu tìm kiếm", example = "10-03-2026") @RequestParam(required = false) String startDate,
                                                     @Parameter(description = "Ngày kết thúc tìm kiếm", example = "20-03-2026") @RequestParam(required = false) String endDate,
                                                     @Parameter(description = "Trạng thái đơn hàng", example = "1") @RequestParam(required = false) Integer status,
                                                     Pageable pageable) {
        Page<BookingOrderMerchantPageView> page = sysBookingOrderMerchantService.searchBookingOrderMerchant(code, transactionCode, startDate, endDate, status, pageable);
        return new ResponseObject(page);
    }

    @GetMapping("/{id}/items")
    public ResponseObject detailBookingOrderMerchant(@Parameter(description = "Id của đơn hàng", example = "G1SDXdsqw64") @PathVariable String id,
                                                     Pageable pageable) throws ResourceNotFound {
        BookingOrderMerchantView<BookingOrderItemView> response = sysBookingOrderMerchantService.detailBookingOrderMerchant(id, pageable);
        return new ResponseObject(response);
    }

    @PostMapping("/confirm-payment")
    @PreAuthorize("hasAuthority(T(com.nv.bookingservice.infrastructure.constants.Constant$BookingOrderMerchantManagement).CONFIRM_PAYMENT_MERCHANT)")
    @Operation(
            summary = "Xác nhận/Cập nhật thanh toán đơn hàng của nhà bán",
            description = "Yêu cầu quyền CONFIRM_PAYMENT_MERCHANT.",
            security = @SecurityRequirement(name = "token"),
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    content = @Content(schema = @Schema(
                            implementation = BookingOrderMerchantConfirmForm.class
                    ))
            )
    )
    public ResponseObject confirmBookingOrderMerchant(@RequestBody @Valid BookingOrderMerchantConfirmForm request) throws ResourceNotFound {
        return sysBookingOrderMerchantService.confirmBookingOrderMerchant(request);
    }

    @PostMapping("/export-excel/detail")
    @PreAuthorize("hasAuthority(T(com.nv.bookingservice.infrastructure.constants.Constant$BookingOrderManagement).EXPORT_EXCEL_ORDER_MANAGEMENT)")
    @Operation(
            summary = "Yêu cầu xuất file excel trong detail đơn hàng của nhà bán",
            description = "Yêu cầu quyền EXPORT_EXCEL_ORDER_MANAGEMENT.",
            security = @SecurityRequirement(name = "token"),
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    content = @Content(schema = @Schema(
                            implementation = ExportForm.class
                    ))
            )
    )
    public ResponseEntity<byte[]> exportInDetail(@RequestBody ExportForm form) throws ResourceNotFound {
        return sysBookingOrderMerchantService.exportInDetail(form.getId());
    }

}
