package com.nv.bookingservice.api.view.invoice;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class InvoiceCountView {
    private Long total;

    private Integer awaiting;

    private Integer exported;
}
