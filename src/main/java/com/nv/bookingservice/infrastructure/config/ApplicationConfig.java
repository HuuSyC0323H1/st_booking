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

    @Value("${tool.url}")
    private String toolUrl;

    @Value("${internal.gateway.url}")
    private String internalUrl;

    @Value("${tool.config}")
    private String toolConfig;

    @Value("${send.mail.exchange}")
    private String sendMailExchange;

    @Value("${send.mail.routingkey}")
    private String sendMailRoutingKey;

    @Value("${st.handler.noti.exchange}")
    private String handlerNotiExchange;

    @Value("${st.handler.noti.routingkey}")
    public String handlerNotiRoutingKey;

    @Value("${transfer.file.exchange}")
    private String transferFileExchange;

    @Value("${transfer.file.routingkey}")
    private String transferFileRoutingKey;

    @Value("${storage.transfer.exchange}")
    private String storageTransferExchange;

    @Value("${storage.transfer.routingkey}")
    private String storageTransferRoutingkey;

    @Value("${update.rate.exchange}")
    private String updateRateExchange;

    @Value("${booking.lock.merchant.queue}")
    private String lockMerchantQueue;

    @Value("${update.rate.routingkey}")
    private String updateRateRoutingKey;

    @Value("${bucket.tmp}")
    private String bucketTmp;

    @Value("${bucket.service}")
    private String bucketService;

    @Value("${bucket.cms}")
    private String bucketCms;

    @Value("${config.constant.lat.region.default}")
    public Double latRegionDefault;

    @Value("${config.constant.lon.region.default}")
    public Double lonRegionDefault;

    @Value("${get.users.info}")
    private String usersInfoUrl;

    @Value("${content.detail.url}")
    private String contentUrl;
}
