package com.nv.bookingservice.api.view.user;

import lombok.Data;

@Data
public class UsersInfoView {
    private String uuid;
    private String name;
    private Integer typeRole;
}
