package com.nv.bookingservice.api.view.product;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductStatusItemView {
    private Integer status;
    private String name;
    private Integer countStatus;
    public ProductStatusItemView(Integer status, Long countStatus) {
        this.status = status;
        this.countStatus = countStatus != null ? countStatus.intValue() : 0;
    }
}
