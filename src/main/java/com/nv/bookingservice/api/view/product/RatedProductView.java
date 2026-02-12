package com.nv.bookingservice.api.view.product;

import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class RatedProductView {
    private String commentId;
    private String userName;
    private Integer rating;
    private String commentContent;
    private List<String> images;
    private String productName;
    private LocalDate created;
    private String userAvatar;
}
