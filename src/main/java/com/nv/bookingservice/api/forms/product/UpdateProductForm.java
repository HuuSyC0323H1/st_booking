package com.nv.bookingservice.api.forms.product;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.nv.bookingservice.infrastructure.constants.Message;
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
public class UpdateProductForm {

    @NotBlank(message = Message.NOT_NULL)
    private String name;

    @NotNull(message = Message.NOT_NULL)
    private Integer status;

    @NotNull(message = Message.NOT_NULL)
    private Integer timeDay;

    @NotNull(message = Message.NOT_NULL)
    private Integer timeNight;

    @NotBlank(message = Message.NOT_NULL)
    private String productTypeId;

    @NotBlank(message = Message.NOT_NULL)
    private String productTypeCode;

    @NotBlank(message = Message.NOT_NULL)
    private String shortDescription;

    @NotBlank(message = Message.NOT_NULL)
    private String description;

    @NotEmpty(message = Message.NOT_EMPTY)
    private List<ProductLocationForm> productLocations;

    @NotEmpty(message = Message.NOT_EMPTY)
    private List<String> thumbnail;

    @NotBlank(message = Message.NOT_NULL)
    private String video;

    @Size(max = 20)
    @Valid
    private List<ProductImagesDescriptionForm> productImagesDescription;

    @Valid
    private List<ProductPoliciesForm> productPolicies;

    @Valid
    private List<ProductPackageForm> packages;

    @NotBlank(message = Message.NOT_NULL)
    private String updatedBy;
}
