package com.nv.bookingservice.api.forms.product;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductPackageProgramForm {

    private String name;

    private Integer type;

    private String dateApply;

    private List<DayTimeOfPackageForm> dayTimeOfPackageForms;

    private List<CustomerPriceForm> customerPriceForms;
}
