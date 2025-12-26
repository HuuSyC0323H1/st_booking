package com.nv.bookingservice.api.forms.product;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.nv.bookingservice.infrastructure.constants.Message;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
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

    @Valid
    private List<ProductPackageUpPointForm> upPoints;

    private String description;

    @Valid
    private List<GroupPackageScheduleForm> groupPackageScheduleForms;

    private String regulationsCustomer;

    @Valid
    private List<PackageObjectForm> packageObjectForms;

    @Valid
    private List<PackageSurchargeForm> packageSurcharges;
}
