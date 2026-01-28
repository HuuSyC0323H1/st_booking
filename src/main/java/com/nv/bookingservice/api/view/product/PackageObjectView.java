package com.nv.bookingservice.api.view.product;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PackageObjectView {

    private Long id;

    private String name;

    private Long objectId;

    private Long listPrice;

    private Integer minimumQuantity;

    private Integer multiples;
}
