package com.nv.bookingservice.api.controllers.sys.order;

import com.nv.bookingservice.api.forms.order.BookingOrderCustomerConfirmForm;
import com.nv.bookingservice.api.forms.order.BookingOrderCustomerUpdateForm;
import com.nv.bookingservice.api.view.ResponseObject;
import com.nv.bookingservice.infrastructure.exception.ResourceNotFound;
import com.nv.bookingservice.service.order.SysBookingOrderCustomerService;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/sys/v1/booking/product/order/customer")
@Tag(name = "Danh sách API thanh toán khách hàng")
@RequiredArgsConstructor
public class SysBookingOrderCustomerController {

    private final SysBookingOrderCustomerService sysBookingOrderCustomerService;

    @GetMapping("/search")
//    @PreAuthorize("hasAuthority(T(com.nv.bookingservice.infrastructure.constants.Constant$BookingOrderCustomerManagement).PAGE_PAYMENT_CUSTOMER)")
    public ResponseObject searchBookingOrderCustomer(@Parameter(description = "Mã yêu cầu", example = "Hb45sdSDFV26") @RequestParam(required = false, name = "requestCode")
                                                     @Size(max = 50, message = "REQUEST_CODE_MAX_LENGTH") @Pattern(regexp = "^[a-zA-Z0-9]*$", message = "REQUEST_CODE_INVALID_FORMAT") String requestCode,
                                                     @Parameter(description = "Mã đơn hàng", example = "Hb45sdSDFV26") @RequestParam(required = false, name = "orderCode")
                                                     @Size(max = 50, message = "TRANSACTION_CODE_MAX_LENGTH_50") @Pattern(regexp = "^[a-zA-Z0-9]*$", message = "TRANSACTION_CODE_INVALID_FORMAT") String orderCode,
                                                     @Parameter(description = "Ngày bắt đầu tìm kiếm", example = "10-03-2026") @RequestParam(required = false, name = "startDate") LocalDateTime startDate,
                                                     @Parameter(description = "Ngày kết thúc tìm kiếm", example = "13-03-2026") @RequestParam(required = false, name = "endDate") LocalDateTime endDate,
                                                     @Parameter(description = "Trạng thái yêu cầu", example = "0") @RequestParam(required = false, name = "status") Integer status,
                                                     Pageable pageable) {
//        Page<BookingOrderCustomerPageView> page = sysBookingOrderCustomerService.searchBookingOrderCustomer(requestCode, orderCode, startDate, endDate, status, pageable);
        return new ResponseObject(sysBookingOrderCustomerService.search(requestCode, orderCode, startDate, endDate, status, pageable));
    }

    @GetMapping("/id")
    public ResponseObject detailBookingOrderCustomer(@Parameter(description = "Id của đơn hàng", example = "G1SDXdsqw64") @RequestParam String id) {
        return new ResponseObject(sysBookingOrderCustomerService.detail(id));
    }

    @PostMapping("/confirm-payment")
//    @PreAuthorize("hasAuthority(T(com.nv.bookingservice.infrastructure.constants.Constant$BookingOrderCustomerManagement).CONFIRM_PAYMENT_CUSTOMER)")
    public ResponseObject confirmBookingOrderCustomer(@RequestBody @Valid BookingOrderCustomerConfirmForm request) {
        return new ResponseObject(sysBookingOrderCustomerService.confirmBookingOrderCustomer(request));
    }

    @PostMapping("/update-bank-info")
//    @PreAuthorize("hasAuthority(T(com.nv.bookingservice.infrastructure.constants.Constant$BookingOrderCustomerManagement).UPDATE_PAYMENT_CUSTOMER)")
    public ResponseObject updateBookingOrderCustomer(@RequestBody @Valid BookingOrderCustomerUpdateForm request) {
        return new ResponseObject(sysBookingOrderCustomerService.updateBookingOrderCustomer(request));
    }


}
