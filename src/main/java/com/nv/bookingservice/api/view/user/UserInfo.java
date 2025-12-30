package com.nv.bookingservice.api.view.user;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import org.springframework.stereotype.Component;

import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
@Component("userInfo")
public class UserInfo {
    private Long id;

    private String uuid;

    private String username;

    private String mobile;

    private String email;

    private String fullname;

    private String imageProfile;

    private Integer status;

    private List<String> permissions;

    private Integer typeRole;

    private String device;

    private Integer role;
}
