package com.nv.bookingservice.api.view.product;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.ALWAYS)
public class ProductLocationView {

    private Long id;

    private String idLocation;

    private String nameLocation;

    private Boolean isPlace;

    private String regionName;

    private Double latitude;

    private Double longitude;

    private String regionId;
}
