package com.nv.bookingservice.api.view.product;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

@Data
public class DetailProductViewApp {

    private Long id;

    private String name;

    private String description;

    @JsonIgnore
    private String thumbnail;

    private List<String> urlImage;

    private ProductTypeView productType;

    private List<ProductLocationView> locations;

    private BigDecimal listPrice;

    private Integer bookedCount;

    private List<ProductImagesView> productImages;

    private List<ProductPoliciesView> productPolicies;

    private List<ProductPackageView> productPackages;

    public List<String> getUrlImage() {
        return Arrays.asList(thumbnail.split(","));
    }
}
