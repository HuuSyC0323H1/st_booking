package com.nv.bookingservice.infrastructure.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Created by Huu Sy on 10/4/2024
 *
 * @author : Huu Sy
 * @date : 10/4/2024
 * @project : travel_moment_service
 */
@Configuration
public class SpringDocConfig implements WebMvcConfigurer {
    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(getApiInfo())
                .addServersItem(new Server()
                        .url("https://business-dev.sentrip.vn")
                        .description("Development Api server"))
                .addServersItem(new Server()
                        .url("http://st-business.local:32263")
                        .description("Development Sys server"))
                .addServersItem(new Server()
                        .url("https://business-staging.sentrip.vn")
                        .description("Staging Api server"))
                .addServersItem(new Server()
                        .url("http://st-business.local:32743")
                        .description("Staging Sys server"));
    }

    private Info getApiInfo() {
        return new Info().title("API documentation booking app")
                .description("description about the API in travel-booking")
                .termsOfService("Terms of service")
                .version("1.0")
                .license(new License().name("booking app service licensessss").url("https://ttpm.namviet-corp.com.vn"));
    }
}