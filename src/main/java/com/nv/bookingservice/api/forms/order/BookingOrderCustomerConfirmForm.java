package com.nv.bookingservice.api.forms.order;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class BookingOrderCustomerConfirmForm {

    private String id;

    private String transactionCode;

    private String transactionInfo;
}
