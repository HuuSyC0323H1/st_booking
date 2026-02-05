package com.nv.bookingservice.api.view.productPackage;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.nv.bookingservice.model.product.ObjectEntity;
import com.nv.bookingservice.model.product.Surcharge;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.ALWAYS)
public class PackageInfoInDetailProduct {
    private List<String> times;
    private List<PackageTime> packageTime;

    @Data
    @JsonInclude(JsonInclude.Include.ALWAYS)
    public static class PackageTime {

        private String time;

        private List<ProductPackageDto> packageDtoList;

    }

    @Data
    @JsonInclude(JsonInclude.Include.ALWAYS)
    public static class ProductPackageDto {
        private Long packageId;
        private String packageName;
        private BigDecimal discount;
        private List<GroupPackageSurchargeDto> groupPackageSurcharges;
        private List<ObjectPricesView> objectPricesView;
    }

    @Data
    @JsonInclude(JsonInclude.Include.ALWAYS)
    public static class PackageSurchargeDto {
        private Long id;
        private Long surchargeId;
        private String surchargeName;
        private String description;
        @JsonIgnore
        private String name;
        private BigDecimal price;
        @JsonIgnore
        private Surcharge surcharge;

        public String getSurchargeName() {
            return surcharge.getName();
        }

        public String getDescription() {
            return surcharge.getDescription();
        }

    }

    @Data
    @JsonInclude(JsonInclude.Include.ALWAYS)
    public static class GroupPackageSurchargeDto {
        private String name;
        private List<PackageSurchargeDto> surcharge;

        public GroupPackageSurchargeDto(String name, List<PackageSurchargeDto> surcharge) {
            this.name = name;
            this.surcharge = surcharge;
        }
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    @JsonInclude(JsonInclude.Include.ALWAYS)
    public static class ObjectPricesView {
        private Long id;

        private Long objectId;

        private String objectName;

        private String objectCode;

        private String objectDescription;

        private BigDecimal price;

        private Integer quantity;

        private Integer minimumQuantity;

        private Integer multiples;

        private BigDecimal platformFee;

        private Integer platformUnit;

        private Integer pricingMethod;

        @JsonIgnore
        private ObjectEntity objectEntity;

        @JsonProperty
        public String getObjectName() {
            return objectEntity.getName();
        }

        @JsonProperty
        public Long getObjectId() {
            return objectEntity.getId();
        }

        @JsonProperty
        public String getObjectCode() {
            return objectEntity.getCode();
        }

        @JsonProperty
        public String getObjectDescription() {
            return objectEntity.getDescription();
        }

        public ObjectPricesView(Long id, Long objectId, String objectName, String objectCode, String objectDescription, BigDecimal price, Integer quantity, ObjectEntity objectEntity) {
            this.id = id;
            this.objectId = objectId;
            this.objectName = objectName;
            this.objectCode = objectCode;
            this.objectDescription = objectDescription;
            this.price = price;
            this.quantity = quantity;
            this.objectEntity = objectEntity;
        }
    }
}
