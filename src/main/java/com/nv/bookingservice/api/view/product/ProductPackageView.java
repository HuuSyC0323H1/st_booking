package com.nv.bookingservice.api.view.product;

import lombok.Data;

import java.util.List;

@Data
public class ProductPackageView {

    private Long id;

    private String code;

    private String name;

    private Integer ticketBookingDeadline;

    private String description;

    private String regulationsCustomer;

    private List<PackageSurchargeView> packageSurcharges;

    private List<PackageUpPointView> upPoints;

    private List<PackageScheduleView> groupPackageScheduleForms;

    private List<PackageObjectView> packageObjectForms;

}
