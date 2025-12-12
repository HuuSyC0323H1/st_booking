package com.nv.bookingservice.infrastructure.security;

import com.nv.bookingservice.api.forms.RequestForm;
import com.nv.bookingservice.infrastructure.object.JwtUser;
import com.nv.bookingservice.service.UserService;
import com.nv.bookingservice.utils.ConvertUtils;
import io.jsonwebtoken.ExpiredJwtException;
import jakarta.annotation.Resource;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@Slf4j
public class JwtRequestFilter extends OncePerRequestFilter {
    @Resource
    private UserService userService;

    @Resource
    private JwtTokenUtil jwtTokenUtil;

    @Resource
    private RedisTemplate redisTemplate;

    @Resource
    private ServletValidator servletValidator;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        final String requestTokenHeader = request.getHeader("NVTRAVEL-TOKEN");
        JwtUser jwtUser;
        String jwtToken;
        String urlPath = request.getRequestURI();

        log.info("[{}] {}", request.getMethod(), request.getRequestURI());

        if (requestTokenHeader != null) {
            jwtToken = requestTokenHeader;
            try {
                jwtUser = jwtTokenUtil.getJwUserFromToken(jwtToken);
            } catch (ExpiredJwtException e) {
                log.error("JWT Token has expired", e);
                response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Token has expired");
                return;
            } catch (Exception e) {
                response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "UNAUTHORIZED");
                return;
            }
            if (jwtUser != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                try {
                    JwtUser userDetails = userService.verifyTokenUser(jwtToken);
                    if (userDetails != null && jwtTokenUtil.validateToken(jwtToken)) {
                        UsernamePasswordAuthenticationToken usernamePasswordAuthenticationToken = new UsernamePasswordAuthenticationToken(
                                userDetails, null, null);
                        usernamePasswordAuthenticationToken
                                .setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                        SecurityContextHolder.getContext().setAuthentication(usernamePasswordAuthenticationToken);
                    } else {
                        sendUnauthorized(response, "UNAUTHORIZED");
                        log.info(HttpServletResponse.SC_UNAUTHORIZED + "UNAUTHORIZED");
                        return;
                    }

                } catch (Exception e) {
                    sendUnauthorized(response, "UNAUTHORIZED");
                    return;
                }
            }
        }

        if (!request.getMethod().equals(HttpMethod.GET.name()) && !request.getMethod().equals(HttpMethod.DELETE.name()) && !isNotJsonBody(urlPath)
                && !urlPath.startsWith("/api/v1/booking/vntrip/postback") && !urlPath.startsWith("/api/v1/booking")) {
            RequestWrapper reqWrapper = new RequestWrapper(request);
            RequestForm req = ConvertUtils.requestToObject(reqWrapper.getBody(), RequestForm.class);
            servletValidator.validate(req);
            chain.doFilter(reqWrapper, response);
        } else {
            chain.doFilter(request, response);
        }
    }

    private boolean isNotJsonBody(String urlPath) {
        String apiRoute = urlPath.replace("/api/v1/", "");

        if (apiRoute.startsWith("booking/swaggeer-ui")
                || apiRoute.startsWith("booking/api-docs")
        ) {
            return true;
        }

        return false;
    }

    private void sendUnauthorized(HttpServletResponse response, String message) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json; charset=UTF-8");
        response.getWriter().write("{\"code\":401,\"message\":\"" + message + "\"}");
        response.getWriter().flush();
    }
}
