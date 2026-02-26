package com.nv.bookingservice.api.controllers.sys.order;

import com.nv.bookingservice.api.forms.order.BookingOrderCancelForm;
import com.nv.bookingservice.api.forms.order.BookingOrderExportForm;
import com.nv.bookingservice.api.forms.order.ConfirmBookingOrderForm;
import com.nv.bookingservice.api.view.ResponseObject;
import com.nv.bookingservice.api.view.order.BookingOrderCountView;
import com.nv.bookingservice.api.view.order.BookingOrderPageView;
import com.nv.bookingservice.api.view.order.BookingOrderView;
import com.nv.bookingservice.infrastructure.exception.ResourceNotFound;
import com.nv.bookingservice.service.order.SysBookingOrderService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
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
    public ResponseObject searchBookingOrder(@RequestParam(required = false) List<String> code,
                                             @RequestParam(required = false) Integer provinceId,
                                             @RequestParam(required = false) String startDate,
                                             @RequestParam(required = false) String endDate,
                                             @RequestParam(required = false) List<String> orderStatus,
                                             @RequestParam(required = false) String nameProduct,
                                             @RequestParam(required = false) Integer productPackageId,
                                             @RequestParam(required = false) String peopleOrder,
                                             @RequestParam(required = false) String phone,
                                             @RequestParam(required = false) String email,
                                             @RequestParam(required = false) List<Integer> productType,
                                             @RequestParam(required = false) String channel,
                                             @RequestParam(required = false) List<Integer> paymentStatus,
                                             @RequestParam(required = false) Double minPrice,
                                             @RequestParam(required = false) Double maxPrice,
                                             @RequestParam(required = false) String nameMerchant,
                                             Pageable pageable) {
        Page<BookingOrderPageView> page = sysBookingOrderService.searchBookingOrder(code, provinceId, startDate, endDate, orderStatus, nameProduct, productPackageId, peopleOrder, phone, email, productType, channel, paymentStatus, minPrice, maxPrice, nameMerchant, pageable);
        return new ResponseObject(page);
    }

    @GetMapping("/{id}")
    public ResponseObject detailBookingOrder(@PathVariable String id) throws ResourceNotFound {
        BookingOrderView bookingOrder = sysBookingOrderService.detailBookingOrder(id);
        return new ResponseObject(bookingOrder);
    }

    @PostMapping("/confirm")
    @PreAuthorize("hasAuthority(T(com.nv.bookingservice.infrastructure.constants.Constant$BookingOrderManagement).CONFIRM_ORDER_MANAGEMENT)")
    public ResponseObject confirmBookingOrder(@RequestBody @Valid ConfirmBookingOrderForm bookingOrder) throws ResourceNotFound {
        return sysBookingOrderService.confirmBookingOrder(bookingOrder);
    }

    @PostMapping("/export-excel")
    @PreAuthorize("hasAuthority(T(com.nv.bookingservice.infrastructure.constants.Constant$BookingOrderManagement).EXPORT_EXCEL_ORDER_MANAGEMENT)")
    public void exportExcel(@RequestBody @Valid BookingOrderExportForm request,
                            HttpServletResponse response) throws IOException {
        response.setContentType(
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader(
                "Content-Disposition",
                "attachment; filename=danh_sach_don_hang.xlsx");
        sysBookingOrderService.exportExcel(request, response);
    }

    @PostMapping("/cancel")
    @PreAuthorize("hasAuthority(T(com.nv.bookingservice.infrastructure.constants.Constant$BookingOrderManagement).CANCEL_ORDER_MANAGEMENT)")
    public ResponseObject cancelBookingOrder(@RequestBody @Valid BookingOrderCancelForm request) throws ResourceNotFound {
        return sysBookingOrderService.cancelBookingOrder(request);
    }

    @PostMapping("/request-payment")
    @PreAuthorize("hasAuthority(T(com.nv.bookingservice.infrastructure.constants.Constant$BookingOrderManagement).REQUEST_PAYMENT_ORDER_MANAGEMENT)")
    public ResponseObject requestPaymentBookingOrderForMerchant(@RequestBody @Valid @NotEmpty List<@NotBlank String> ids) {
        return sysBookingOrderService.requestPaymentBookingOrderForMerchant(ids);
    }

    @GetMapping("/count")
    public ResponseObject countBookingOrdersByOrderStatus() {
        BookingOrderCountView response = sysBookingOrderService.countBookingOrdersByOrderStatus();
        return new ResponseObject(response);
    }

}
