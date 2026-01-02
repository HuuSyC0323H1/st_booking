package com.nv.bookingservice.api.view.product;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.nv.bookingservice.model.product.ProductPackageUpPoint;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

@Data
@JsonInclude(JsonInclude.Include.ALWAYS)
public class DetailProductViewApp {

    private Long id;

    private String name;

    private String description;

    private String shortDescription;

    private String distanceText;

    private Integer distanceToCenter;

    @JsonIgnore
    private String thumbnail;

    private List<String> urlImage;

    private ProductTypeView productType;

    private List<ProductLocationView> locations;

    private String address;

    private BigDecimal listPrice;

    private Integer bookedCount;

    private LocalDate dateSearch;

    private List<ProductImagesView> productImages;

    private List<ProductPoliciesView> productPolicies;

    private List<ProductPackageView> productPackages;

    private List<ProductPackageUpPointView> productUpPoints;

    private List<PackageScheduleView> productSchedules;

    public List<String> getUrlImage() {
        return Arrays.asList(thumbnail.split(","));
    }
}
