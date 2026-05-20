package com.nv.bookingservice.api.view.product;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.math.BigDecimal;

@Data
@JsonInclude(JsonInclude.Include.ALWAYS)
public class ProductCardView {

    private Long id;

    private String name;

    private String thumbnailUrl;

    private BigDecimal listPrice;

    private BigDecimal discountedPrice ;

    private Integer discountPercent;

    private BigDecimal rate;

    private Long commentCount;

    private Integer distance;

    private String distanceText;

    private Integer bookedCount;

    private Integer viewCount;

    private ProductTypeView productType;

    private String detailLink;

    private String address;

    private Boolean isTrend;

    private Boolean isLike;
}
