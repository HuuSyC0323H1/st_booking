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

    @NotBlank(message = Message.NOT_EMPTY)
    private String name;

    @NotNull(message = Message.NOT_NULL)
    private Integer ticketBookingDeadline;

    @NotEmpty(message = Message.NOT_EMPTY)
    @Valid
    private List<ProductPackageUpPointForm> upPoints;

    @NotBlank(message = Message.NOT_EMPTY)
    private String description;

    @NotEmpty(message = Message.NOT_EMPTY)
    @Valid
    private List<GroupPackageScheduleForm> groupPackageScheduleForms;

    @NotBlank(message = Message.NOT_EMPTY)
    private String regulationsCustomer;

    @NotEmpty(message = Message.NOT_EMPTY)
    @Valid
    private List<PackageObjectForm> packageObjectForms;

    @NotEmpty(message = Message.NOT_EMPTY)
    @Valid
    private List<PackageSurchargeForm> packageSurcharges;

    private List<ProductPackageProgramForm> productPackageProgramForms;
}
