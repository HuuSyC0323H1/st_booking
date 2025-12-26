package com.nv.bookingservice.model.elk;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import org.springframework.data.elasticsearch.annotations.Field;

import java.math.BigDecimal;
import java.util.List;

@Data
public class MetaDataElk {

    @JsonProperty("open_hours")
    @Field(value = "open_hours")
    private OpenHoursElk openHours;

    @JsonProperty("relations")
    @Field(value = "relations")
    private List<String> relations;

    @Field(value = "author")
    @JsonProperty("author")
    private String author;

    @Field(value = "editor")
    @JsonProperty("editor")
    private String editor;

    @JsonProperty("entrance_price")
    @Field(value = "entrance_price")
    private BigDecimal entrancePrice;

    @Field(value = "tel_number")
    @JsonProperty("tel_number")
    private String telNumber;

    @Field(value = "email")
    private String email;

    @Field(value = "website")
    private String website;

    @JsonProperty("address")
    @Field(value = "address")
    private String address;

    @JsonProperty("loc")
    @Field(value = "loc")
    private LocElk loc;

    @JsonProperty("distance_to_center")
    @Field(value = "distance_to_center")
    private Integer distanceToCenter;

    @JsonProperty("vr_link")
    @Field(value = "vr_link")
    private String vrLink;

    @JsonProperty("vr_image")
    @Field(value = "vr_image")
    private String vrImage;

    @JsonProperty("ar_check")
    @Field(value = "ar_check")
    private Boolean arCheck;

    @Field(value = "trending")
    private Boolean trending;

    @Field(value = "price")
    private PriceElk price;

    @JsonProperty("is_price")
    @Field(value = "is_price")
    private Boolean isPrice;

    @JsonProperty("standard_rate")
    @Field(value = "standard_rate")
    private Integer standardRate;

    @JsonProperty("area")
    @Field(value = "area")
    private Integer area;

    @JsonProperty("facilities")
    @Field(value = "facilities")
    private List<String> facilities;

    @JsonProperty("approved_by_MBF")
    @Field(value = "approved_by_MBF")
    private Boolean approvedByMBF;

    @JsonProperty("en_translated")
    @Field(value = "en_translated")
    private Boolean enTranslated;

    @JsonProperty("zh_translated")
    @Field(value = "zh_translated")
    private Boolean zhTranslated;
}
