package com.nv.bookingservice.api.view.product;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.util.List;

@Data
@JsonInclude(JsonInclude.Include.ALWAYS)
public class ProductPackageView {

    private Long id;

    private String code;

    private String name;

    private Integer ticketBookingDeadline;

    private String description;

    private String regulationsCustomer;

    private String cancelUnit;

    private Integer cancelDuration;

    private List<PackageSurchargeView> packageSurcharges;

    private List<PackageUpPointView> upPoints;

    private List<PackageScheduleView> groupPackageScheduleForms;

    private List<PackageObjectView> packageObjectForms;

    private List<ProductPoliciesView> productPolicies;
}
