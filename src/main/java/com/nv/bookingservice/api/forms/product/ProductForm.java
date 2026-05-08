package com.nv.bookingservice.api.forms.product;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotBlank;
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
public class ProductForm {

    private String name;

    private Integer status;

    private Integer timeDay;

    private Integer timeNight;

    private Long productTypeId;

    private String shortDescription;

    private String description;

    @Builder.Default
    private List<ProductLocationForm> productLocations = List.of();

    @Builder.Default
    private List<String> thumbnail = List.of();

    private String video;

    @Builder.Default
    private List<ProductImagesDescriptionForm> productImagesDescription = List.of();

    @Builder.Default
    private List<ProductPoliciesForm> productPolicies = List.of();

    @Builder.Default
    private List<ProductPackageForm> packages = List.of();

    private String createdBy;

    private SupplierForm supplier;

}
