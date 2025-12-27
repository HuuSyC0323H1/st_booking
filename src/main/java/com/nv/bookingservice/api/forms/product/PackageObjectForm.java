package com.nv.bookingservice.api.forms.product;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class PackageObjectForm {
    private Long id;

    private Long objectId;

    private Long listPrice;

    private Integer minimumQuantity;

    private Integer multiples;
}
