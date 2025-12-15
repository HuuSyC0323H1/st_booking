package com.nv.bookingservice.infrastructure.security;

import com.nv.bookingservice.infrastructure.object.JwtUser;
import com.nv.bookingservice.service.UserService;
import jakarta.annotation.Resource;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.lang.NonNull;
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

    @Override
    protected void doFilterInternal(HttpServletRequest request, @NonNull HttpServletResponse response, @NonNull FilterChain chain) throws ServletException, IOException {
        final String requestTokenHeader = request.getHeader("NVTRAVEL-TOKEN");
        JwtUser jwtUser;
        String jwtToken;
        String urlPath = request.getRequestURI();

        log.info("[{}] {}", request.getMethod(), request.getRequestURI());
        if (urlPath.startsWith("/sys/") || isWithoutAuthApi(urlPath)) {
            chain.doFilter(request, response);
        } else {
            if (requestTokenHeader != null) {
                jwtToken = requestTokenHeader;
                jwtUser = jwtTokenUtil.getJwUserFromToken(jwtToken);
                if (jwtUser != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                    JwtUser userDetails = userService.verifyTokenUser(jwtToken);
                    if (userDetails != null && jwtTokenUtil.validateToken(jwtToken)) {
                        UsernamePasswordAuthenticationToken usernamePasswordAuthenticationToken = new UsernamePasswordAuthenticationToken(
                                userDetails, null, null);
                        usernamePasswordAuthenticationToken
                                .setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                        SecurityContextHolder.getContext().setAuthentication(usernamePasswordAuthenticationToken);
                        chain.doFilter(request, response);
                    } else {
                        log.info(HttpServletResponse.SC_UNAUTHORIZED + "UNAUTHORIZED");
                        SecurityContextHolder.clearContext();
                        chain.doFilter(request, response);
                    }
                }
            }
        }
    }

    private boolean isWithoutAuthApi(String urlPath) {
        String apiRoute = urlPath.replaceFirst("/api/v\\d+/", "");

        return apiRoute.startsWith("booking/product/search")
                || apiRoute.startsWith("booking/product/detail");
    }
}
