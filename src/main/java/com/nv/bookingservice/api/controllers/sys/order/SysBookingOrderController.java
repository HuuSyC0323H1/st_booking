package com.nv.bookingservice.api.controllers.sys.order;

import com.nv.bookingservice.api.view.ResponseObject;
import com.nv.bookingservice.api.view.order.BookingOrderPageView;
import com.nv.bookingservice.api.view.order.BookingOrderView;
import com.nv.bookingservice.api.forms.order.ConfirmBookingOrderForm;
import com.nv.bookingservice.infrastructure.exception.ResourceNotFound;
import com.nv.bookingservice.service.order.SysBookingOrderService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/sys/v1/booking/product/order")
@Tag(name = "Danh sách API đơn hàng")
@RequiredArgsConstructor
public class SysBookingOrderController {

    private final SysBookingOrderService sysBookingOrderService;

    @GetMapping("/search")
    public ResponseObject searchBookingOrder(@RequestParam(required = false) String code,
                                             @RequestParam(required = false) Integer provinceId,
                                             @RequestParam(required = false) String startDate,
                                             @RequestParam(required = false) String endDate,
                                             @RequestParam(required = false) List<String> orderStatus,
                                             @RequestParam(required = false) String nameProduct,
                                             @RequestParam(required = false) Integer productPackageId,
                                             @RequestParam(required = false) String peopleOrder,
                                             @RequestParam(required = false) String phone,
                                             @RequestParam(required = false) String email,
                                             @RequestParam(required = false) Integer productType,
                                             @RequestParam(required = false) String channel,
                                             @RequestParam(required = false) List<Integer> paymentStatus,
                                             @RequestParam(required = false) Double minPrice,
                                             @RequestParam(required = false) Double maxPrice,
                                             Pageable pageable) {
        Page<BookingOrderPageView> page = sysBookingOrderService.searchBookingOrder(code, provinceId, startDate, endDate, orderStatus, nameProduct, productPackageId, peopleOrder, phone, email, productType, channel, paymentStatus, minPrice, maxPrice, pageable);
        return new ResponseObject(page);
    }

    @GetMapping("/{id}")
    public ResponseObject detailBookingOrder(@PathVariable String id) throws ResourceNotFound {
        BookingOrderView bookingOrder = sysBookingOrderService.detailBookingOrder(id);
        return new ResponseObject(bookingOrder);
    }

    @PostMapping("/confirm")
    public ResponseObject confirmBookingOrder(@RequestBody ConfirmBookingOrderForm bookingOrder) throws ResourceNotFound {
        return sysBookingOrderService.confirmBookingOrder(bookingOrder);
    }

}
