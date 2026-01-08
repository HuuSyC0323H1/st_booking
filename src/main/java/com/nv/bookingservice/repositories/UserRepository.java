package com.nv.bookingservice.repositories;

import com.nv.bookingservice.api.view.ResponseObject;
import com.nv.bookingservice.api.view.user.UserInfo;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

/**
 * @author NV-Dev
 */
@SuppressWarnings("unchecked")
public interface UserRepository {

    ResponseObject getInfo(String token);

    List<UserInfo> getUserId(List<Long> id);

    List<UserInfo> getUserAdmin(String token);

    ResponseObject findUser(String token, HttpServletResponse response) throws IOException;
}
