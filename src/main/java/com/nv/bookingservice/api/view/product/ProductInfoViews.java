package com.nv.bookingservice.api.view.product;

import lombok.Data;

import java.util.List;

@Data
public class ProductInfoViews {
    private Long productId;
    private Long programId;
    private String name;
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
