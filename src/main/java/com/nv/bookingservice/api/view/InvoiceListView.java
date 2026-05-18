package com.nv.bookingservice.api.view;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class InvoiceListView {
    private String id;
    private String orderCode;
    private String partnerName;
    private String orderInfo;
    private String inputInvoiceNumber;
    private String outputInvoiceNumber;
    private String outputInvoiceFile;
    private BigDecimal totalPrice;
    private int invoiceStatus;
    private LocalDateTime createAt;
    private LocalDateTime updatedAt;
}
