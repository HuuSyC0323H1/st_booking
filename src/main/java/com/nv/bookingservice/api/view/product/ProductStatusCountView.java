package com.nv.bookingservice.api.view.product;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductStatusCountView {
    private Integer total;
    private List<ProductStatusItemView> items;
}
