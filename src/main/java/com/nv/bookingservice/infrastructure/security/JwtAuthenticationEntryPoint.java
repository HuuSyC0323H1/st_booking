package com.nv.bookingservice.infrastructure.security;

import com.nv.bookingservice.service.MessageTemplateService;
import com.nv.bookingservice.utils.Utils;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.Serial;
import java.io.Serializable;

@Component
public class JwtAuthenticationEntryPoint implements AuthenticationEntryPoint, Serializable {
    @Serial
    private static final long serialVersionUID = -7858869558953243875L;

    @Resource
    private MessageTemplateService messageTemplateService;

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
                         AuthenticationException authException) throws IOException {
        String langCode = Utils.getLangCode(request);
        String message = messageTemplateService.getMessageTemplate("SC_UNAUTHORIZED",langCode);

        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json;charset=UTF-8");

        response.getWriter().write("""
            {
              "code": 401,
              "errorCode": "SC_UNAUTHORIZED",
              "message": "%s"
            }
        """.formatted(message));
    }
}
