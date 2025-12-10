package com.nv.bookingservice.infrastructure.vntrip.payload.request;

import lombok.Data;

/**
 * @author Tieppv
 * @date 4/23/2025 - 4:19 PM
 * Description: Authentication body request
 */
@Data
public class AuthenticationRequest {
    private String username;
    private String password;
}
