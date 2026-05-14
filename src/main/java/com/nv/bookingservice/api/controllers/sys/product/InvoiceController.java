package com.nv.bookingservice.api.controllers.sys.product;
import com.nv.bookingservice.api.forms.EnterOutputInvoiceForm;
import com.nv.bookingservice.api.view.ResponseObject;
import com.nv.bookingservice.api.view.invoice.InvoiceCountView;
import com.nv.bookingservice.api.view.order.BookingOrderCountView;
import com.nv.bookingservice.service.InvoiceService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

@RestController
@AllArgsConstructor
@RequestMapping(value = "/sys/v1/booking/product/invoice")
@Tag(name = "Danh sách API quản lý hoá đơn")
public class InvoiceController {
    private final InvoiceService invoiceService;

    @GetMapping("/page")
    public ResponseObject invoiceList(@RequestParam(defaultValue = "0") int page,
                                      @RequestParam(defaultValue = "10") int size,
                                      @RequestParam(required = false) Integer invoiceStatus,
                                      @RequestParam (required = false) String outputNumber,
                                      @RequestParam (required = false) String inputNumber,
                                      @RequestParam (required = false) String orderCode,
                                      @RequestParam (required = false) String startDate,
                                      @RequestParam (required = false) String endDate) {
        Pageable pageable = PageRequest.of(page, size);
        return new ResponseObject(invoiceService.invoiceList(pageable, invoiceStatus, outputNumber, inputNumber, orderCode, startDate, endDate));
    }

    @PutMapping("/enterOutPutInvoice")
    public ResponseObject enterOutPutInvoice(@RequestParam String id, @RequestBody EnterOutputInvoiceForm form) {
        return new ResponseObject(invoiceService.enterOutPutInvoice(id, form));
    }

    @GetMapping("/count")
    public ResponseObject countInvoiceByStatus() {
        InvoiceCountView response = invoiceService.countByInvoiceStatus();
        return new ResponseObject(response);
    }

}
