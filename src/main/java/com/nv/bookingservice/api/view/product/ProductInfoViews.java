package com.nv.bookingservice.api.view.product;

import lombok.Data;

import java.util.List;

@Data
public class ProductInfoViews {
    private Long productId;
    private String name;
    private ProductTypeView productType;
    private String type;
    private String from;
    private String to;
    List<PackageListOptionView> listPackages;

    @Data
    public static class PackageListOptionView{
        private Long id;
        private String name;
    }


}
