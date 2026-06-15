package com.nv.bookingservice.api.view.productPackage;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class BookingDeadline {

    private Long productPackageId;
    private Integer ticketBookingDeadline;
}
