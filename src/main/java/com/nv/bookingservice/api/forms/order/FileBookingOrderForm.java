package com.nv.bookingservice.api.forms.order;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class FileBookingOrderForm {

    private String url;

    private String name;

    private String uuidAccount;

    private LocalDateTime createdAt;
}
