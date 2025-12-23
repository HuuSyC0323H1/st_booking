package com.nv.bookingservice.api.forms.product;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PackageObjectForm {
    private Long id;

    private Long objectId;

    private Long listPrice;

    private Integer minimumQuantity;

    private Integer multiples;
}
