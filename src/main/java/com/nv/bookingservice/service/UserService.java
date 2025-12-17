package com.nv.bookingservice.service;

import com.nv.bookingservice.infrastructure.object.JwtUser;

public interface UserService {

    JwtUser verifyTokenUser(String token);

    JwtUser verifyTokenUserInTool(String token);
}
