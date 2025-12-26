package com.nv.bookingservice.api.forms.product;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.nv.bookingservice.validation.CreateProductValid;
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
@CreateProductValid
@JsonIgnoreProperties(ignoreUnknown = true)
public class ProductForm {

    private String name;

    private Integer status;

    private Integer timeDay;

    private Integer timeNight;

    private Long productTypeId;

    private String shortDescription;

    private String description;

    @Valid
    private List<ProductLocationForm> productLocations;

    private List<String> thumbnail;

    private String video;

    @Valid
    private List<ProductImagesDescriptionForm> productImagesDescription;

    @Valid
    private List<ProductPoliciesForm> productPolicies;

    @Valid
    private List<ProductPackageForm> packages;

    private String createdBy;
}
