package com.nv.bookingservice.api.view.user;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import org.springframework.stereotype.Component;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
@Component("userInfo")
public class UserInfo {
    private Long id;

    private String username;

    private String mobile;

    private String email;

    private String fullname;

    private String imageProfile;
}
