package com.nv.bookingservice.infrastructure.config;

import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Getter
@Component
public class ApplicationConfig {

    @Value("${user.get.info.url}")
    private String getInfoUrl;

    @Value("${chesumPrivateKey}")
    private String chesumPrivateKey;

    @Value("${jwt.tokenKey}")
    private String tokenKey;

    @Value("${jwt.tokenSecret}")
    private String tokenSecret;

    @Value("${payment.transaction.detail.url}")
    public String paymentTransactionDetailUrl;

    @Value("${payment.make.url}")
    public String paymentMakeUrl;

    @Value("${list.user.info}")
    public String userIdUrl;

    @Value("${external.api.url}")
    public String externalApiUrl;

    @Value("${cdn.url}")
    private String cdnUrl;

    @Value("${app.url}")
    private String appUrl;

    @Value("${internal.gateway.url}")
    private String internalUrl;

    @Value("${tool.config}")
    private String toolConfig;

    @Value("${send.mail.exchange}")
    private String sendMailExchange;

    @Value("${send.mail.routingkey}")
    private String sendMailRoutingKey;
}
