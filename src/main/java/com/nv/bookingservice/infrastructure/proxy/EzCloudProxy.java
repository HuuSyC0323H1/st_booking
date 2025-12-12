package com.nv.bookingservice.infrastructure.proxy;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nv.bookingservice.api.view.TicketBookingDetailView;
import com.nv.bookingservice.api.view.TicketView;
import com.nv.bookingservice.infrastructure.ezcloud.payload.request.*;
import com.nv.bookingservice.infrastructure.ezcloud.payload.response.*;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.http.*;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Repository;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.net.InetSocketAddress;
import java.net.Proxy;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author Tieppv
 * @date 10/17/2025 - 2:19 PM
 * Description:
 */
@Repository
@Slf4j
public class EzCloudProxy {
    @Value("${ezcloud.server.url}")
    private String serverUrl;

    @Value("${ezcloud.api-key}")
    private String apiKey;

    @Value("${ezcloud.secret-key}")
    private String secretKey;

    private RestTemplate restTemplate;

    @Resource
    ObjectMapper mapper = new ObjectMapper();

    private static final String BASE_URL = "/api/ticket/v1.0";
    private static final String GET_SITE = BASE_URL + "/content/site";
    private static final String GET_LOCATION = BASE_URL + "/content/location";
    private static final String GET_TYPE = BASE_URL + "/content/type";
    private static final String GET_TICKET = BASE_URL + "/content/ticket";
    private static final String SEARCH_AVAILABILITY_SITE = BASE_URL + "/availability/search-site";
    private static final String SEARCH_AVAILABILITY_TICKET = BASE_URL + "/availability/search-ticket";
    private static final String GET_LIST_PAYMENT_METHOD = BASE_URL + "/payment/list";
    private static final String CREATE_BOOKING = BASE_URL + "/booking/create";
    private static final String GET_BOOKING_DETAIL = BASE_URL + "/booking/detail";
    private static final String VIEW_TICKET = BASE_URL + "/booking/view-ticket";
    private static final String CANCEL_BOOKING = BASE_URL + "/booking/cancel";
    private static final String CONFIRM_PAYMENT = BASE_URL + "/booking/confirm";


    @Resource
    private Environment env;

    @PostConstruct
    private void initializeRestTemplate() {
        if ("true".equalsIgnoreCase(env.getProperty("proxy.enabled"))) {
            Proxy proxy = new Proxy(Proxy.Type.HTTP, new InetSocketAddress(
                    env.getProperty("http.proxy.host"),
                    Integer.parseInt(env.getProperty("http.proxy.port"))
            ));
            SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
            requestFactory.setProxy(proxy);
            requestFactory.setConnectTimeout(300000); // 5 phút
            requestFactory.setReadTimeout(300000);
            this.restTemplate = new RestTemplate(requestFactory);
        } else {
            this.restTemplate = new RestTemplate();
        }
        this.mapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
    }

    public String confirmPayment(ConfirmPaymentRequest request) {
        Map<String, Object> params = request != null ? mapper.convertValue(request, Map.class) : new HashMap<>();

        EzCloudResponse res = executePost(CONFIRM_PAYMENT, params);

        log.info("Request EZ CONFIRM_PAYMENT: {}", params);
        log.info("Response EZ CONFIRM_PAYMENT: {}", res);

        return mapper.convertValue(res.getMessage(), new TypeReference<>() {});
    }

    public String cancelBooking(CancelBookingRequest request) {
        Map<String, Object> params = request != null ? mapper.convertValue(request, Map.class) : new HashMap<>();

        EzCloudResponse res = executePost(CANCEL_BOOKING, params);

        log.info("Request EZ CANCEL_BOOKING: {}", params);
        log.info("Response EZ CANCEL_BOOKING: {}", res);

        return mapper.convertValue(res.getData(), new TypeReference<>() {});
    }

    public List<TicketView> viewTicket(String bookingCode, String hashCode, String langCode) {
        Map<String, Object> params = new HashMap<>();
        if (langCode != null) {
            params.put("lang", langCode);
        }
        params.put("hashCode", hashCode);
        params.put("bookingCode", bookingCode);

        EzCloudResponse res = executePost(VIEW_TICKET, params);
        log.info("Request EZ view ticket: {}", params);
        log.info("Response EZ view ticket: {}", res);

        return mapper.convertValue(res.getData(), new TypeReference<>() {});
    }

    public TicketBookingDetailView getTicketBookingDetail(String bookingCode, String customerEmail, String langCode) {
        Map<String, Object> params = new HashMap<>();
        if (langCode != null) {
            params.put("lang", langCode);
        }
        params.put("bookingCode", bookingCode);
        params.put("customerEmail", customerEmail);

        EzCloudResponse res = executePost(GET_BOOKING_DETAIL, params);
        log.info("Request EZ GET_BOOKING_DETAIL: {}", params);

        return mapper.convertValue(res.getData(), new TypeReference<>() {});
    }

    public CreateBookingResponse createBooking(CreateBookingRequest request) {
        Map<String, Object> params = request != null ? mapper.convertValue(request, Map.class) : new HashMap<>();

        EzCloudResponse res = executePost(CREATE_BOOKING, params);

        CreateBookingResponse bookingResponse;
        if (res.getData() != null) {
            bookingResponse = mapper.convertValue(res.getData(), new TypeReference<>() {});
        } else {
            bookingResponse = new CreateBookingResponse();
        }
        bookingResponse.setMessage(res.getMessage());
        bookingResponse.setResCode(res.getCode());

        log.info("Request EZ CREATE_BOOKING: {}", params);
        log.info("Response EZ CREATE_BOOKING: {}", res);

        return bookingResponse;
    }

    public List<PaymentMethodResponse> getListPaymentMethod(Integer siteId, String langCode) {
        Map<String, Object> params = new HashMap<>();
        if (langCode != null) {
            params.put("lang", langCode);
        }
        if (siteId != null) {
            params.put("siteId", siteId);
        }

        EzCloudResponse res = executePost(GET_LIST_PAYMENT_METHOD, params);

        return mapper.convertValue(res.getData(), new TypeReference<>() {});
    }

    public AvailabilityTicketResponse searchAvailabilityTicket(SearchAvailabilityTicketRequest search) {
        Map<String, Object> params = search != null ? mapper.convertValue(search, Map.class) : new HashMap<>();

        EzCloudResponse res = executePost(SEARCH_AVAILABILITY_TICKET, params);

        log.info("Request EZ SEARCH_AVAILABILITY_TICKET: {}", params);

        return mapper.convertValue(res.getData(), new TypeReference<>() {});
    }

    public AvailabilitySiteResponse searchAvailabilitySite(SearchAvailabilitySiteRequest search) {
        Map<String, Object> params = search != null ? mapper.convertValue(search, Map.class) : new HashMap<>();

        EzCloudResponse res = executePost(SEARCH_AVAILABILITY_SITE, params);

        log.info("Request EZ SEARCH_AVAILABILITY_SITE: {}", params);

        return mapper.convertValue(res.getData(), new TypeReference<>() {});
    }

    public List<ContentTicketResponse> getTicketBySiteId(Integer siteId, String langCode) {
        if (StringUtils.isBlank(langCode)) {
            langCode = "vi";
        }

        if (siteId == null) return new ArrayList<>();

        Map<String, Object> params = new HashMap<>();
        params.put("lang", langCode);
        params.put("siteId", siteId);

        EzCloudResponse res = executePost(GET_TICKET, params);

        return mapper.convertValue(res.getData(), new TypeReference<>() {});
    }

    public List<ContentTypeResponse> getAllContentType(String langCode) {
        if (StringUtils.isBlank(langCode)) {
            langCode = "vi";
        }

        Map<String, Object> params = new HashMap<>();
        params.put("lang", langCode);

        EzCloudResponse res = executePost(GET_TYPE, params);

        return mapper.convertValue(res.getData(), new TypeReference<>() {});
    }

    public List<ContentLocationResponse> getAllContentLocation(String langCode) {
        if (StringUtils.isBlank(langCode)) {
            langCode = "vi";
        }

        Map<String, Object> params = new HashMap<>();
        params.put("lang", langCode);

        EzCloudResponse res = executePost(GET_LOCATION, params);

        return mapper.convertValue(res.getData(), new TypeReference<>() {});
    }


    /** Lấy danh sách khu vui chơi */
    public List<ContentSiteResponse.SiteItem> getAllSites(String langCode) {
        List<ContentSiteResponse.SiteItem> siteItemList = new ArrayList<>();

        if (StringUtils.isBlank(langCode)) {
            langCode = "vi";
        }

        int page = 1;
        int size = 50;

        int total = -1;
        int totalPage = 1;

        do {
            Map<String, Object> body = new HashMap<>();
            body.put("page", page);
            body.put("size", size);
            body.put("lang", langCode);

            EzCloudResponse root = executePost(GET_SITE, body);
            ContentSiteResponse contentSiteResponse = mapper.convertValue(root.getData(), ContentSiteResponse.class);
            siteItemList.addAll(contentSiteResponse.getSites());

            // Tính tổng trang
            if (total == -1) {
                total = ObjectUtils.defaultIfNull(contentSiteResponse.getTotal(), -1);
                if (total > 0) {
                    totalPage = (int) Math.ceil((double) total / size);
                }
            }

            page++;
        } while (page <= totalPage);

        return siteItemList;
    }

    public EzCloudResponse executePost(String path, Map<String, Object> body) {
        String url = serverUrl + path;
        if (body == null) body = new HashMap<>();

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, buildHeaders());

        try {
            ResponseEntity<EzCloudResponse> response = restTemplate.exchange(url, HttpMethod.POST, entity, EzCloudResponse.class);
            return response.getBody();
        } catch (HttpClientErrorException e) {
            log.error("OneAPI POST error: " + e.getStatusCode() + " - " + e.getResponseBodyAsString());
        }
        return null;
    }


    private HttpHeaders buildHeaders() {
        String timestamp = String.valueOf(Instant.now().getEpochSecond());
        String signature = DigestUtils.sha256Hex(apiKey + secretKey + timestamp);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", "EZ APIKey=" + apiKey + ",Timestamp=" + timestamp + ",Signature=" + signature);
        return headers;
    }
}
