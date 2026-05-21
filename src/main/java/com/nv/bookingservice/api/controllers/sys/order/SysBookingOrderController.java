package com.nv.bookingservice.api.controllers.sys.order;

import com.nv.bookingservice.api.forms.order.BookingOrderCancelForm;
import com.nv.bookingservice.api.forms.order.BookingOrderExportForm;
import com.nv.bookingservice.api.forms.order.ConfirmBookingOrderForm;
import com.nv.bookingservice.api.forms.order.ExportOrderForm;
import com.nv.bookingservice.api.view.ResponseObject;
import com.nv.bookingservice.api.view.order.BookingOrderCountView;
import com.nv.bookingservice.api.view.order.BookingOrderPageView;
import com.nv.bookingservice.api.view.order.BookingOrderView;
import com.nv.bookingservice.infrastructure.exception.ResourceNotFound;
import com.nv.bookingservice.service.order.SysBookingOrderService;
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

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/sys/v1/booking/product/order")
@Tag(name = "Danh sách API đơn hàng")
@RequiredArgsConstructor
public class SysBookingOrderController {

    private final SysBookingOrderService sysBookingOrderService;

    @GetMapping("/search")
    @PreAuthorize("hasAuthority(T(com.nv.bookingservice.infrastructure.constants.Constant$BookingOrderManagement).PAGE_ORDER_MANAGEMENT)")
    public ResponseObject searchBookingOrder(@Parameter(description = "Mã đơn hàng", example = "Hb45sdSDFV26") @RequestParam(required = false) List<String> code,
                                             @Parameter(description = "Id của tỉnh/thành phố", example = "69e03642d04944aa43098493") @RequestParam(required = false) String regionId,
                                             @Parameter(description = "Thời gian bắt đầu", example = "10-03-2026") @RequestParam(required = false) String startDate,
                                             @Parameter(description = "Thời gian kết thúc", example = "20-03-2026") @RequestParam(required = false) String endDate,
                                             @Parameter(description = "Trạng thái đơn hàng", example = "[1,2,3,4,5,6]") @RequestParam(required = false) List<String> orderStatus,
                                             @Parameter(description = "Tên dịch vụ", example = "Vé khu vui chơi Vim") @RequestParam(required = false) String nameProduct,
                                             @Parameter(description = "Id của gói dịch vụ", example = "1") @RequestParam(required = false) Integer productPackageId,
                                             @Parameter(description = "Người đặt hàng", example = "Hữu Sỹ") @RequestParam(required = false) String peopleOrder,
                                             @Parameter(description = "Số điện thoại tìm kiếm", example = "0357430578") @RequestParam(required = false) String phone,
                                             @Parameter(description = "Email tìm kiếm", example = "1") @RequestParam(required = false) String email,
                                             @Parameter(description = "Id của loại dịch vụ tìm kiếm", example = "[1,2,3]") @RequestParam(required = false) List<Integer> productType,
                                             @Parameter(description = "Nguồn", example = "APP") @RequestParam(required = false) String channel,
                                             @Parameter(description = "Trạng thái thanh toán", example = "[1,2,3,4]") @RequestParam(required = false) List<Integer> paymentStatus,
                                             @Parameter(description = "Giá tối thiểu của đơn hàng tìm kiếm", example = "0") @RequestParam(required = false) Double minPrice,
                                             @Parameter(description = "Giá tối đa của đơn hàng tìm kiếm", example = "100000") @RequestParam(required = false) Double maxPrice,
                                             @Parameter(description = "Nhà cung cấp", example = "ad0e9556-a840-46bb-9d49-b5d8a29129f4") @RequestParam(required = false) String nameMerchant,
                                             @Parameter(description = "Nhân viên xử lý", example = "32cba4c6-9f9e-4b3e-b77d-1a2b3813b4ed") @RequestParam(required = false) String nameStaff,
                                             @Parameter(description = "Lấy danh sách đơn hàng tour để yêu cầu thanh toán", example = "true | false") @RequestParam(defaultValue = "false") Boolean isRequestPayment,
                                             @Parameter(description = "Thời gian sử dụng", example = "2026-04-03") @RequestParam(required = false) String checkInDate,
                                             Pageable pageable) {
        Page<BookingOrderPageView> page = sysBookingOrderService.searchBookingOrder(code, regionId, startDate, endDate, orderStatus, nameProduct, productPackageId, peopleOrder, phone, email, productType, channel, paymentStatus, minPrice, maxPrice, nameMerchant, nameStaff, isRequestPayment, checkInDate, pageable);
        return new ResponseObject(page);
    }

    @GetMapping("/{id}")
    public ResponseObject detailBookingOrder(@Parameter(description = "Id của đon hàng", example = "G1SDXdsqw64") @PathVariable String id) throws ResourceNotFound {
        BookingOrderView bookingOrder = sysBookingOrderService.detailBookingOrder(id);
        return new ResponseObject(bookingOrder);
    }

    @PostMapping("/confirm")
    @PreAuthorize("hasAuthority(T(com.nv.bookingservice.infrastructure.constants.Constant$BookingOrderManagement).CONFIRM_ORDER_MANAGEMENT)")
    @Operation(
            summary = "Xác nhận đơn đặt dịch vụ (Confirm Booking Order) của Khách hàng",
            description = "Chuyển trạng thái đơn hàng sang đã xác nhận. Yêu cầu quyền CONFIRM_ORDER_MANAGEMENT.",
            security = @SecurityRequirement(name = "token"),
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    content = @Content(schema = @Schema(
                            implementation = ConfirmBookingOrderForm.class
                    ))
            )
    )
    public ResponseObject confirmBookingOrder(@RequestBody @Valid ConfirmBookingOrderForm bookingOrder) throws ResourceNotFound {
        return sysBookingOrderService.confirmBookingOrder(bookingOrder);
    }

    @PostMapping("/export-excel")
    @PreAuthorize("hasAuthority(T(com.nv.bookingservice.infrastructure.constants.Constant$BookingOrderManagement).EXPORT_EXCEL_ORDER_MANAGEMENT)")
    @Operation(
            summary = "Xuất excel đơn đặt dịch vụ (Confirm Booking Order) của Khách hàng",
            description = "Có thể xuất theo số lượng chọn hoặc tất cả. Yêu cầu quyền EXPORT_EXCEL_ORDER_MANAGEMENT.",
            security = @SecurityRequirement(name = "token"),
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    content = @Content(schema = @Schema(
                            implementation = BookingOrderExportForm.class
                    ))
            )
    )
    public ResponseEntity<byte[]> exportExcel(@RequestBody @Valid BookingOrderExportForm request) throws IOException {
        return sysBookingOrderService.exportExcel(request);
    }

    @PostMapping("/cancel")
    @PreAuthorize("hasAuthority(T(com.nv.bookingservice.infrastructure.constants.Constant$BookingOrderManagement).CANCEL_ORDER_MANAGEMENT)")
    @Operation(
            summary = "Hủy đơn hàng của khách hàng dành cho admin",
            description = "Yêu cầu quyền CANCEL_ORDER_MANAGEMENT.",
            security = @SecurityRequirement(name = "token"),
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    content = @Content(schema = @Schema(
                            implementation = BookingOrderCancelForm.class
                    ))
            )
    )
    public ResponseObject cancelBookingOrder(@RequestBody @Valid BookingOrderCancelForm request) {
        return sysBookingOrderService.cancelBookingOrder(request);
    }

    @PostMapping("/request-payment")
    @PreAuthorize("hasAuthority(T(com.nv.bookingservice.infrastructure.constants.Constant$BookingOrderManagement).REQUEST_PAYMENT_ORDER_MANAGEMENT)")
    @Operation(
            summary = "Yêu cầu đi tiền các đơn hàng có dịch vụ về lịch trình và du thuyền",
            description = "Yêu cầu quyền REQUEST_PAYMENT_ORDER_MANAGEMENT.",
            security = @SecurityRequirement(name = "token"),
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    content = @Content(schema = @Schema(
                            implementation = ExportOrderForm.class
                    ))
            )
    )
    public ResponseObject requestPaymentBookingOrderForMerchant(@RequestBody ExportOrderForm form)
    {
        return sysBookingOrderService.requestPaymentBookingOrderForMerchant(form.getIds());
    }

    @GetMapping("/count")
    public ResponseObject countBookingOrdersByOrderStatus() {
        BookingOrderCountView response = sysBookingOrderService.countBookingOrdersByOrderStatus();
        return new ResponseObject(response);
    }
}
