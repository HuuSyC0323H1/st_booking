package com.nv.bookingservice.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nv.bookingservice.api.view.ResponseObject;
import com.nv.bookingservice.api.view.user.UserInfo;
import com.nv.bookingservice.infrastructure.constants.ErrorCode;
import com.nv.bookingservice.infrastructure.exception.NVException;
import com.nv.bookingservice.infrastructure.object.JwtUser;
import com.nv.bookingservice.repositories.UserRepository;
import com.nv.bookingservice.service.UserService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class UserServiceImpl implements UserService {

    @Resource
    private UserRepository userRepository;

    @Override
    public JwtUser verifyTokenUser(String token) {
        ObjectMapper mapper = new ObjectMapper();
        try {
            ResponseObject userResponse = userRepository.getInfo(token);
            UserInfo user = mapper.convertValue(userResponse.getData(), UserInfo.class);
            return new JwtUser(user.getUsername(), user.getId(), user.getMobile());
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            throw new NVException(ErrorCode.TOKEN_INVALID);
        }
    }

    @Override
    public JwtUser verifyTokenUserInTool(String token, HttpServletResponse response) {
        ObjectMapper mapper = new ObjectMapper();
        try {
            ResponseObject userResponse = userRepository.findUser(token, response);
            if (userResponse != null) {
                if (userResponse.getErrorCode() != null
                        && userResponse.getErrorCode().equals(ErrorCode.LOCK_ACCOUNT_MERCHANT.toString())) {
                    throw new NVException(ErrorCode.LOCK_ACCOUNT_MERCHANT);
                }
                UserInfo user = mapper.convertValue(userResponse.getData(), UserInfo.class);
                return new JwtUser(user.getUsername(), user.getEmail(), user.getUuid(), user.getPermissions(),
                        user.getTypeRole());
            } else
                return null;
        } catch (Exception e) {
            return null;
        }
    }
}
