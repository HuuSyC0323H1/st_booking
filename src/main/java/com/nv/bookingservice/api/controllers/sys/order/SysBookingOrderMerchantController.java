package com.nv.bookingservice.api.controllers.sys.order;

import com.nv.bookingservice.api.forms.order.BookingOrderMerchantConfirmForm;
import com.nv.bookingservice.api.view.ResponseObject;
import com.nv.bookingservice.api.view.order.BookingOrderMerchantPageView;
import com.nv.bookingservice.api.view.order.BookingOrderMerchantView;
import com.nv.bookingservice.infrastructure.exception.ResourceNotFound;
import com.nv.bookingservice.service.order.SysBookingOrderMerchantService;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/sys/v1/booking/product/order-merchant")
@Tag(name = "Danh sách API thanh toán nhà bán")
@RequiredArgsConstructor
public class SysBookingOrderMerchantController {

    private final SysBookingOrderMerchantService sysBookingOrderMerchantService;

    @GetMapping("/search")
    @PreAuthorize("hasAuthority(T(com.nv.bookingservice.infrastructure.constants.Constant$BookingOrderMerchantManagement).PAGE_PAYMENT_MERCHANT)")
    public ResponseObject searchBookingOrderMerchant(@RequestParam(required = false) String code,
                                                     @RequestParam(required = false) String transactionCode,
                                                     @RequestParam(required = false) String updatedAt,
                                                     @RequestParam(required = false) Integer status,
                                                     Pageable pageable) {
        Page<BookingOrderMerchantPageView> page = sysBookingOrderMerchantService.searchBookingOrderMerchant(code, transactionCode, updatedAt, status, pageable);
        return new ResponseObject(page);
    }

    @GetMapping("/{id}")
    public ResponseObject detailBookingOrderMerchant(@PathVariable String id) throws ResourceNotFound {
        BookingOrderMerchantView response = sysBookingOrderMerchantService.detailBookingOrderMerchant(id);
        return new ResponseObject(response);
    }

    @PostMapping("/confirm-payment")
    @PreAuthorize("hasAuthority(T(com.nv.bookingservice.infrastructure.constants.Constant$BookingOrderMerchantManagement).CONFIRM_PAYMENT_MERCHANT)")
    public ResponseObject confirmBookingOrderMerchant(@RequestBody @Valid BookingOrderMerchantConfirmForm request) throws ResourceNotFound {
        return sysBookingOrderMerchantService.confirmBookingOrderMerchant(request);
    }
}
