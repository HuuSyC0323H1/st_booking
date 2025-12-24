package com.nv.bookingservice.api.forms.product;

import lombok.Data;

import java.util.List;

@Data
public class ProductPackageProgramUpdateForm {
    private Long id;

    private String name;

    private Integer type;

    private List<DayTimeOfPackageFormUpdate> dayTimeOfPackageForms;

    private List<CustomerPriceFormUpdate> customerPriceForms;
}
