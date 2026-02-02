package com.nv.bookingservice.api.view.order;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class MapBookingOrderView {

    private String peopleOrder;

    private String productType;

    private List<String> packageName;

    private List<String> provinceName;
}
