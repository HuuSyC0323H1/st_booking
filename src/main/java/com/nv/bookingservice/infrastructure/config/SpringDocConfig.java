package com.nv.bookingservice.infrastructure.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Created by Huu Sy on 24/12/2025
 *
 * @author : Huu Sy
 * @date : 24/12/2025
 * @project : booking_service
 */
@Configuration
public class SpringDocConfig implements WebMvcConfigurer {
    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(getApiInfo())
                .addSecurityItem(new SecurityRequirement().addList("NVTRAVEL-TOKEN"))
                .components(new Components()
                        .addSecuritySchemes("NVTRAVEL-TOKEN",
                                new SecurityScheme()
                                        .type(SecurityScheme.Type.APIKEY)
                                        .in(SecurityScheme.In.HEADER)
                                        .name("NVTRAVEL-TOKEN")))
                .addServersItem(new Server()
                        .url("/")
                        .description("Api server"));
    }

    private Info getApiInfo() {
        return new Info().title("API documentation booking app")
                .description("description about the API in travel-booking")
                .termsOfService("Terms of service")
                .version("1.0")
                .license(new License().name("booking app service licensessss").url("https://ttpm.namviet-corp.com.vn"));
    }
}