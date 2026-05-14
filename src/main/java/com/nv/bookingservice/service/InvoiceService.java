package com.nv.bookingservice.service;
import com.nv.bookingservice.api.forms.EnterOutputInvoiceForm;
import com.nv.bookingservice.api.view.InvoiceListView;
import com.nv.bookingservice.api.view.invoice.InvoiceCountView;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface InvoiceService {
    Page<InvoiceListView> invoiceList(Pageable pageable, Integer invoiceStatus, String outputNumber,String inputNumber,String orderCode,String startDate,String endDate);
    InvoiceListView enterOutPutInvoice (String id, EnterOutputInvoiceForm form);
    InvoiceCountView countByInvoiceStatus ();
}
