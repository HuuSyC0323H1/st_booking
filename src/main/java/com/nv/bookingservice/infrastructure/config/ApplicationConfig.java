package com.nv.bookingservice.infrastructure.config;

import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Getter
@Component
public class ApplicationConfig {

    @Value("${chesumPrivateKey}")
    private String chesumPrivateKey;

    @Value("${jwt.tokenKey}")
    private String tokenKey;

    @Value("${jwt.tokenSecret}")
    private String tokenSecret;

    @Value("${user.url}")
    public String userUrl;

    @Value("${sys.user.url}")
    public String sysUserUrl;

    @Value("${payment.url}")
    public String paymentUrl;

    @Value("${cdn.url}")
    private String cdnUrl;

    @Value("${business.url}")
    private String businessUrl;

    @Value("${tool.url}")
    private String toolUrl;

    @Value("${web.url}")
    private String webUrl;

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

    @Value("${order.delay.exchange}")
    private String orderDelayExchange;

    @Value("${order.delay.routingkey}")
    private String orderDelayRoutingKey;

    @Value("${order.process.queue}")
    private String orderProcessQueue;

    @Value("${booking.send.mail.exchange}")
    private String bookingSendMailExchange;

    @Value("${booking.send.mail.routingkey}")
    private String bookingSendMailRoutingkey;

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

    @Value("${url.hn}")
    private String urlHn;

    @Value("${url.hcm}")
    private String urlHcm;

    @Value("${url.dn}")
    private String urlDn;

    @Value("${url.pq}")
    private String urlPq;

    @Value("${url.nt}")
    private String urlNt;

    @Value("${url.hl}")
    private String urlHl;

    @Value("${url.hue}")
    private String urlHue;

    @Value("${url.dl}")
    private String urlDl;

    @Value("${url.nb}")
    private String urlNb;

    @Value("${url.sp}")
    private String urlSp;

    @Value("${url.qb}")
    private String urlQb;

    @Value("${url.qn}")
    private String urlQn;

    @Value("${url.pt}")
    private String urlPt;

    @Value("${url.hg}")
    private String urlHg;

    @Value("${ezcloud.markup.price.percent}")
    private String ezMarkupPricePercent;

    @Value("${uuid.account.admin.system.platform.ecommerce}")
    private String uuidAccountAdminSystemPlatformEcommerce;

    @Value("${reason.cancel.order}")
    private String reasonCancelOrder;

    @Value("${type.cancel.order}")
    private String typeCancelOrder;

}
