package com.nv.bookingservice.service;

import com.nv.bookingservice.infrastructure.object.JwtUser;
import jakarta.servlet.http.HttpServletResponse;

public interface UserService {

    JwtUser verifyTokenUser(String token);

    JwtUser verifyTokenUserInTool(String token, HttpServletResponse response);
}
