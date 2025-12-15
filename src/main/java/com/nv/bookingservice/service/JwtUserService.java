package com.nv.bookingservice.service;

import com.nv.bookingservice.infrastructure.object.JwtUser;
import org.springframework.stereotype.Service;

@Service
public interface JwtUserService {
    JwtUser getUser();

    JwtUser getUser(String token);

    String getTokenFromRequest();
}
