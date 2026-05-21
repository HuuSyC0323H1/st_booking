package com.nv.bookingservice.api.controllers.sys.product;

import com.nv.bookingservice.api.forms.EnterOutputInvoiceForm;
import com.nv.bookingservice.api.view.ResponseObject;
import com.nv.bookingservice.service.InvoiceService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@AllArgsConstructor
@RequestMapping(value = "/sys/v1/booking/product/invoice")
@Tag(name = "Danh sách API quản lý hoá đơn")
public class InvoiceController {
    private final InvoiceService invoiceService;

    @GetMapping("/page")
    @PreAuthorize("hasAuthority(T(com.nv.bookingservice.infrastructure.constants.Constant$BookingInvoiceManagement).PAGE_INVOICE)")
    public ResponseObject invoiceList(
                                      @RequestParam(required = false) Integer invoiceStatus,
                                      @RequestParam (required = false) String outputNumber,
                                      @RequestParam (required = false) String inputNumber,
                                      @RequestParam (required = false) String orderCode,
                                      @RequestParam (required = false) String startDate,
                                      @RequestParam (required = false) String endDate,
                                      Pageable pageable) {

        return new ResponseObject(invoiceService.invoiceList(pageable, invoiceStatus, outputNumber, inputNumber, orderCode, startDate, endDate));
    }

    @PutMapping("/enterOutputInvoice")
    @PreAuthorize("hasAuthority(T(com.nv.bookingservice.infrastructure.constants.Constant$BookingInvoiceManagement).UPDATE_INVOICE)")
    public ResponseObject enterOutPutInvoice(@Valid @RequestBody EnterOutputInvoiceForm form) {
        return new ResponseObject(invoiceService.enterOutPutInvoice(form));
    }


}
