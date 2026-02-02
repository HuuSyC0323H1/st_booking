package com.nv.bookingservice.api.view.user;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class UsersInfoView {
    private String uuid;
    private String name;
    private Integer typeRole;
    private List<Integer> tourType;
}
