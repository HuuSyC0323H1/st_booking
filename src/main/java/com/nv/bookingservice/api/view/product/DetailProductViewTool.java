package com.nv.bookingservice.api.view.product;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.ALWAYS)
public class DetailProductViewTool {

    private String id;

    private String name;

    private SupplierView supplier;

    private String code;

    private Integer timeDay;

    private Integer timeNight;

    private String reasonReject;

    private String productTypeId;

    private String productTypeName;

    private BigDecimal price;

    private String productTypeCode;

    private String shortDescription;

    private String description;

    private List<ProductLocationView> productLocations;

    private List<String> thumbnail;

    private String video;

    private List<ProductImagesDescriptionView> productImagesDescription;

    private List<ProductPoliciesView> productPolicies;

    private List<ProductPackageView> packages;

    private String createdBy;

    @JsonFormat(pattern = "dd-MM-yyyy HH:mm:ss")
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    private Integer status;
}