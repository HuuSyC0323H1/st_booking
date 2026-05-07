package com.nv.bookingservice.api.forms.product;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.nv.bookingservice.infrastructure.validate.UpPointRequired;
import com.nv.bookingservice.infrastructure.validate.validator.UpPointGroup;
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

    @Builder.Default
    @UpPointRequired(groups = UpPointGroup.class)
    private List<ProductPackageUpPointForm> upPoints = List.of();

    private String description;

    @Builder.Default
    private List<GroupPackageScheduleForm> groupPackageScheduleForms = List.of();

    private String regulationsCustomer;

    @Builder.Default
    private List<PackageObjectForm> packageObjectForms = List.of();

    @Builder.Default
    private List<PackageSurchargeForm> packageSurcharges = List.of();
}
