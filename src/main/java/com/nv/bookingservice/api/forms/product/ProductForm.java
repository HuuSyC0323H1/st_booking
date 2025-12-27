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
public class ProductForm {

    private String name;

    private Integer status;

    private Integer timeDay;

    private Integer timeNight;

    private Long productTypeId;

    private String shortDescription;

    private String description;

    private List<ProductLocationForm> productLocations;

    private List<String> thumbnail;

    private String video;

    private List<ProductImagesDescriptionForm> productImagesDescription;

    private List<ProductPoliciesForm> productPolicies;

    private List<ProductPackageForm> packages;

    private String createdBy;
}
