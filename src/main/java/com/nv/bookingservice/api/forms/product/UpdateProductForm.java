package com.nv.bookingservice.api.forms.product;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.nv.bookingservice.validation.UpdateProductValid;
import jakarta.validation.Valid;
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
@UpdateProductValid
public class UpdateProductForm {
    private String name;
    private Integer status;
    private Integer timeDay;
    private Integer timeNight;
    private String productTypeId;
    private String productTypeCode;
    private String shortDescription;
    private String description;

    @Valid
    private List<ProductLocationForm> productLocations;

    @Valid
    private List<String> thumbnail;

    private String video;

    @Valid
    private List<ProductImagesDescriptionForm> productImagesDescription;

    @Valid
    private List<ProductPoliciesForm> productPolicies;

    @Valid
    private List<ProductPackageForm> packages;

    private String updatedBy;
}
