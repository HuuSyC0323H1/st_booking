package com.nv.bookingservice.service.impl;

import com.nv.bookingservice.infrastructure.config.ApplicationConfig;
import com.nv.bookingservice.infrastructure.constants.ErrorCode;
import com.nv.bookingservice.infrastructure.exception.NVException;
import com.nv.bookingservice.infrastructure.object.JwtUser;
import com.nv.bookingservice.service.JwtUserService;
import com.nv.bookingservice.service.UserService;
import io.jsonwebtoken.Jwts;
import jakarta.servlet.http.HttpServletRequest;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Lazy;
import org.springframework.context.annotation.PropertySource;
import org.springframework.stereotype.Service;

import java.util.Base64;

@Service
@PropertySource("classpath:application.properties")
@ConfigurationProperties("jwt")
@Getter
@Setter
@Slf4j
public class JwtUserServiceImpl implements JwtUserService {

    @Autowired
    @Lazy
    private UserService userService;

    @Autowired
    private HttpServletRequest httpServletRequest;

    @Autowired
    private ApplicationConfig applicationConfig;

    private int tokenExpire;
    private String tokenSecret;
    private String tokenKey;
    private String encodedSecret;

    private String getJwtTokenSecret() {
        String jwtTokenSecret = applicationConfig.getTokenSecret();

        if (jwtTokenSecret == null) {
            jwtTokenSecret = this.tokenSecret;
        }

        return jwtTokenSecret;
    }

    protected String getEncodeSecret() {
        String jwtTokenSecret = getJwtTokenSecret();

        if (StringUtils.isEmpty(jwtTokenSecret)) {
            throw new IllegalArgumentException("JWT secret cannot be null or empty.");
        }

        return Base64.getEncoder().encodeToString(jwtTokenSecret.getBytes());
    }

    @Override
    public JwtUser getUser() {
        String token = httpServletRequest.getHeader(tokenKey);
        return getUser(token);
    }

    @Override
    public JwtUser getUser(String token) {

        try {
            Jwts.parser()
                    .setSigningKey(getEncodeSecret())
                    .parseClaimsJws(token)
                    .getBody();

        } catch (Exception e) {
            throw new NVException(ErrorCode.TOKEN_INVALID);
        }
        return userService.verifyTokenUser(token);
    }

    @Override
    public String getTokenFromRequest() {
        return httpServletRequest.getHeader(tokenKey);
    }
}
