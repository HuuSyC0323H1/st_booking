package com.nv.bookingservice.infrastructure.security;

import jakarta.annotation.Resource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import java.util.List;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity()
public class WebSecurityConfig {

    @Resource
    private JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint;

    @Resource
    private JwtAccessDeniedHandler accessDeniedHandler;

    @Resource
    private UserDetailsService jwtUserDetailsService;

    @Resource
    private JwtRequestFilter jwtRequestFilter;

    @Resource
    public void configureGlobal(AuthenticationManagerBuilder auth) throws Exception {
        auth.userDetailsService(jwtUserDetailsService).passwordEncoder(new BCryptPasswordEncoder());
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration) throws Exception {
        return authenticationConfiguration.getAuthenticationManager();
    }

    private static final List<String> PERMIT_ALL_URLS = List.of(
            "/api/v1/booking/partner/**",
            "/api/v1/booking/swagger-ui/**",
            "/api/v1/booking/api-docs/**",
            "/api/v1/booking/swagger-ui.html",
            "/api/v1/booking/vntrip/**",
            "/api/v1/booking/ticket/webhooks",
            "/sys/v1/booking/banks",
            "/sys/v1/booking/product/location/**",
            "/sys/v1/booking/product/surcharge/**",
            "/sys/v1/booking/product/product-type",
            "/sys/v1/booking/product/product-type-policy",
            "/sys/v1/booking/product/object",
            "/sys/v1/booking/product/find-price-location",
            "/sys/v1/booking/product/detail-info",
            "/api/v1/booking/product/search",
            "/api/v1/booking/product/detail",
            "/api/v1/booking/product/faq-active",
            "/api/v1/booking/product/location/**",
            "/api/v1/booking/product/product-type",
            "/api/v1/booking/product/home/top10",
            "/api/v1/booking/product/detail/package-info",
            "/api/v1/booking/product/month-price",
            "/api/v1/booking/product/attractions-top",
            "/api/v1/booking/product/home/inspiration",
            "/api/v1/booking/product/suggest",
            "/api/v1/booking/product/detail",
            "/api/v1/booking/ticket/create-booking",
            "/sys/v1/booking/banks",
            "/api/v1/booking/reason",
            "/sys/v1/booking/region",
            "/sys/v1/booking/reason",
            "/api/v1/booking/banks"
    );

    @Bean
    protected SecurityFilterChain configure(HttpSecurity httpSecurity) throws Exception {
        httpSecurity.csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(authorizationManagerRequestMatcherRegistry ->
                        authorizationManagerRequestMatcherRegistry.requestMatchers(PERMIT_ALL_URLS.toArray(new String[0])).permitAll()
                                .anyRequest().authenticated())
                .httpBasic(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .sessionManagement(httpSecuritySessionManagementConfigurer
                        -> httpSecuritySessionManagementConfigurer.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(e ->
                        e.authenticationEntryPoint(jwtAuthenticationEntryPoint).accessDeniedHandler(accessDeniedHandler));
        httpSecurity.addFilterBefore(jwtRequestFilter, UsernamePasswordAuthenticationFilter.class);
        return httpSecurity.build();
    }
}
