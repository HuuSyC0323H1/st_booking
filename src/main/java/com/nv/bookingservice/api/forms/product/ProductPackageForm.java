package com.nv.bookingservice.api.forms.product;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class ProductPackageForm {
    private Long id;

    private String name;

    private Integer ticketBookingDeadline;

    private List<ProductPackageUpPointForm> upPoints;

    private String description;

    private List<GroupPackageScheduleForm> groupPackageScheduleForms;

    private String regulationsCustomer;

    private List<PackageObjectForm> packageObjectForms;

    private List<PackageSurchargeForm> packageSurcharges;
}
