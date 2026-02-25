package com.nv.bookingservice.api.view.product;

import lombok.Data;

import java.util.List;

@Data
public class PackageOptionView {
    private Long productId;
    private String productName;
    private Long programId;
    private String programName;
    private Long productTypeId;
    private String productTypeName;
    private List<PackageOption> packageOptions;
    @Data
    public class PackageOption {
        private Long packageId;
        private String packageName;
        private Boolean isSelected;
    }


}
