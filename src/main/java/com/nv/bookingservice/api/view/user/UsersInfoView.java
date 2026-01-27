package com.nv.bookingservice.api.view.user;

import lombok.Data;

import java.util.List;

@Data
public class UsersInfoView {
    private String uuid;
    private String name;
    private Integer typeRole;
    private List<Integer> tourType;
}
