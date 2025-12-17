package com.nv.bookingservice.api.forms.product;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.nv.bookingservice.infrastructure.constants.Message;
import com.nv.bookingservice.model.product.ProductImagesDescription;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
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

    @NotBlank(message = Message.NOT_EMPTY)
    private String name;

    @NotNull(message = Message.NOT_NULL)
    private Integer status;

    @NotNull(message = Message.NOT_NULL)
    private Integer timeDay;

    @NotNull(message = Message.NOT_NULL)
    private Integer timeNight;

    @NotBlank(message = Message.NOT_EMPTY)
    private String productTypeId;

    @NotBlank(message = Message.NOT_EMPTY)
    private String productTypeCode;

    @NotBlank(message = Message.NOT_EMPTY)
    private String shortDescription;

    @NotBlank(message = Message.NOT_EMPTY)
    private String description;

    @NotEmpty(message = Message.NOT_EMPTY)
    @Valid
    private List<ProductLocationForm> productLocations;

    @NotEmpty(message = Message.NOT_EMPTY)
    private List<String> thumbnail;

    private String video;

    @NotEmpty(message = Message.NOT_EMPTY)
    @Size(message = Message.LENGTH_20, max = 20)
    @Valid
    private List<ProductImagesDescriptionForm> productImagesDescription;

    @Valid
    private List<ProductPoliciesForm> productPolicies;

    @NotEmpty(message = Message.NOT_EMPTY)
    @Valid
    private List<ProductPackageForm> packages;

    private String createdBy;
}
