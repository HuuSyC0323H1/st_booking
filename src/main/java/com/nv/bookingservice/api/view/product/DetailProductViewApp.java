package com.nv.bookingservice.api.view.product;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Data
@JsonInclude(JsonInclude.Include.ALWAYS)
public class DetailProductViewApp {

    private Long id;

    private String name;

    private String description;

    private String shortDescription;

    private String distanceText;

    private Integer distanceToCenter;

    private List<String> urlImage;

    private List<Map<String, Object>> openHours;

    private String linkShare;

    private ProductTypeView productType;

    private List<ProductLocationView> locations;

    private String address;

    private BigDecimal listPrice;

    private Integer bookedCount;

    private LocalDate dateSearch;

    private Long commentCount;

    private Long count1;

    private Long count2;

    private Long count3;

    private Long count4;

    private Long count5;

    @JsonIgnore
    private BigDecimal rate;

    private BigDecimal evaluatePoint;

    private String evaluateText;

    private String icon;

    private List<ProductImagesView> productImages;

    private List<ProductPoliciesView> productPolicies;

    private List<ProductPackageView> productPackages;

    private List<ProductPackageUpPointView> productUpPoints;

    private List<PackageScheduleView> productSchedules;

    public Long getCommentCount() {
        return commentCount == null ? 0L : commentCount;
    }

    public Long getCount1() {
        return count1 == null ? 0L : count1;
    }

    public Long getCount2() {
        return count2 == null ? 0L : count2;
    }

    public Long getCount3() {
        return count3 == null ? 0L : count3;
    }

    public Long getCount4() {
        return count4 == null ? 0L : count4;
    }

    public Long getCount5() {
        return count5 == null ? 0L : count5;
    }

    public BigDecimal getEvaluatePoint() {
        return rate == null ? BigDecimal.TEN.divide(BigDecimal.valueOf(2)) : rate.divide(BigDecimal.valueOf(2));
    }
}
