package com.nv.bookingservice.infrastructure.object;

import lombok.Data;

@Data
public class JwtUser {
    private Long id;
    private String role = "USER";
    private String username;
    private String mobile;

    public JwtUser(long id, String role) {
        this.id = id;
        this.role = role;
    }

    public JwtUser(String username, long id, String mobile) {
        this.id = id;
        this.username = username;
        this.role = "USER";
        this.mobile = mobile;
    }
}

