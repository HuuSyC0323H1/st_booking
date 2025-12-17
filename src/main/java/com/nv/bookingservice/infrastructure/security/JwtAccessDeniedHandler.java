package com.nv.bookingservice.infrastructure.security;

import com.nv.bookingservice.service.MessageTemplateService;
import com.nv.bookingservice.utils.Utils;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class JwtAccessDeniedHandler implements AccessDeniedHandler {

    @Resource
    private MessageTemplateService messageTemplateService;

    @Override
    public void handle(HttpServletRequest request,
                       HttpServletResponse response,
                       AccessDeniedException accessDeniedException) throws IOException {

        String langCode = Utils.getLangCode(request);
        if (langCode == null) langCode = "vi";

        String message = messageTemplateService
                .getMessageTemplate("SC_FORBIDDEN", langCode);

        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        response.setContentType("application/json;charset=UTF-8");

        response.getWriter().write("""
            {
              "code": 403,
              "errorCode": "SC_FORBIDDEN",
              "message": "%s"
            }
        """.formatted(message));
    }
}