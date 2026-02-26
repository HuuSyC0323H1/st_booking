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
import org.springframework.security.authentication.InsufficientAuthenticationException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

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

        try {
            log.info("[{}] {}", request.getMethod(), request.getRequestURI());
            if (urlPath.startsWith("/sys/") || isWithoutAuthApi(urlPath)) {
                if (urlPath.startsWith("/sys/v1/booking/product/") && !isWithoutAuthSys(urlPath)) {
                    String tokenHeader = request.getHeader("Authorization");
                    String token = null;
                    if (StringUtils.hasText(tokenHeader) && tokenHeader.startsWith("Bearer ")) {
                        token = tokenHeader.substring(7);
                    }
                    if (token != null) {
                        JwtUser userDetails = userService.verifyTokenUserInTool(token, response);
                        if (userDetails != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                            List<GrantedAuthority> authorities = userDetails.getRole().stream()
                                    .map(role -> (GrantedAuthority) new SimpleGrantedAuthority(role.toUpperCase()))
                                    .toList();
                            UsernamePasswordAuthenticationToken usernamePasswordAuthenticationToken = new UsernamePasswordAuthenticationToken(
                                    userDetails, null, authorities);
                            usernamePasswordAuthenticationToken
                                    .setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                            SecurityContextHolder.getContext().setAuthentication(usernamePasswordAuthenticationToken);
                        } else {
                            log.info(HttpServletResponse.SC_UNAUTHORIZED + " UN AUTHORIZED");
                            return;
                        }
                    }
                }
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
                        } else {
                            log.info(HttpServletResponse.SC_UNAUTHORIZED + "UNAUTHORIZED");
                            SecurityContextHolder.clearContext();
                        }
                    }
                }
                chain.doFilter(request, response);
            }
        } catch (Exception e) {
            request.setAttribute("JWT_ERROR_CODE", e.getMessage());
            throw new InsufficientAuthenticationException(e.getMessage(), e);
        }
    }

    private boolean isWithoutAuthApi(String urlPath) {
        String apiRoute = urlPath.replaceFirst("/api/v\\d+/", "");

        return apiRoute.startsWith("booking/product/search")
                || apiRoute.startsWith("booking/product/location")
                || apiRoute.startsWith("booking/product/detail")
                || apiRoute.startsWith("booking/product/faq-active")
                || apiRoute.startsWith("booking/product/detail/package-info")
                || apiRoute.startsWith("booking/product/month-price")
                || apiRoute.startsWith("booking/product/attractions-top")
                || apiRoute.startsWith("booking/product/surcharge");
    }

    private boolean isWithoutAuthSys(String urlPath) {
        String apiRoute = urlPath.replaceFirst("/sys/v\\d+/", "");

        return apiRoute.startsWith("booking/product/product-type")
                || apiRoute.startsWith("booking/product/product-type-policy")
                || apiRoute.startsWith("booking/product/find-price-location")
                || apiRoute.startsWith("booking/product/location/provinces")
                || apiRoute.startsWith("booking/product/location/wards")
                || apiRoute.startsWith("booking/product/detail-info");
    }
}
