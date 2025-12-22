package com.nv.bookingservice.infrastructure.object;

import lombok.Data;

import java.util.List;

@Data
public class JwtUser {
    private Long id;
    private List<String> role;
    private String username;
    private String email;
    private String mobile;
    private String uuid;

    public JwtUser(long id, String role) {
        this.id = id;
        this.role = List.of(role);
    }

    public JwtUser(String username, long id, String mobile) {
        this.id = id;
        this.username = username;
        this.role = List.of("USER");
        this.mobile = mobile;
    }

    public JwtUser(String username, String email, String uuid, List<String> permissions) {
        this.uuid = uuid;
        this.username = username;
        this.email = email;
        this.role = permissions;
    }
}

