package com.nv.bookingservice.api.view;

import com.nv.bookingservice.api.forms.ticket.CreateBookingForm;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * @author Tieppv
 * @date 11/3/2025 - 3:16 PM
 * Description:
 */
@SuppressWarnings("java:S1068")
@Data
public class CartDetailItemView {
    private String type;
    private String itemId;
    private String title;
    private Integer quantity;
    private Double price;
    private Boolean expired = false;
    private Map<String, Object> moreInfo;
    private List<CreateBookingForm.Coupon> coupons;
    private String image;
}