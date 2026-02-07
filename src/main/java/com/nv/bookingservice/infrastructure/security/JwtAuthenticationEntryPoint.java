package com.nv.bookingservice.infrastructure.security;

import com.nv.bookingservice.infrastructure.constants.ErrorCode;
import com.nv.bookingservice.service.MessageTemplateService;
import com.nv.bookingservice.utils.Utils;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.commons.lang3.StringUtils;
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
        String errorCode = (String) request.getAttribute("JWT_ERROR_CODE");
        errorCode = StringUtils.defaultIfBlank(errorCode, ErrorCode.SC_UNAUTHORIZED.toString());
        String message = messageTemplateService.getMessageTemplate(errorCode, langCode);

        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json;charset=UTF-8");

        response.getWriter().write("""
            {
              "code": 401,
              "errorCode": "%s",
              "message": "%s"
            }
        """.formatted(errorCode, message));
    }
}
