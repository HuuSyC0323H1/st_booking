package com.nv.bookingservice.api.forms.product;

import lombok.Data;

@Data
public class HistoryProductForm {
    private Long userId;
    private Long productId;
}
