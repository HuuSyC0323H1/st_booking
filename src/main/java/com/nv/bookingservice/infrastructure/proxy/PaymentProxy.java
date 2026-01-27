package com.nv.bookingservice.infrastructure.proxy;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nv.bookingservice.api.forms.CreatePaymentForm;
import com.nv.bookingservice.api.view.PaymentGatewayView;
import com.nv.bookingservice.api.view.ResponseObject;
import com.nv.bookingservice.infrastructure.config.ApplicationConfig;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @author Tieppv
 * @date 6/9/2025 - 1:42 PM
 * Description:
 */
@Slf4j
@Component
public class PaymentProxy {
    @Resource
    private ApplicationConfig applicationConfig;

    private static final String GET_PAYMENT_GATEWAY = "/api/v1/payment";
    private static final String CREATE_PAYMENT = "/sys/v1/payment/create";

    @Resource
    private RestTemplate restTemplate;
    @Resource
    private HttpServletRequest servletRequest;

    ObjectMapper mapper = new ObjectMapper();

    public String createPayment(CreatePaymentForm form) {
        String token = servletRequest.getHeader("NVTRAVEL-TOKEN");
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.add(applicationConfig.getTokenKey(), token);

        HttpEntity<Object> entity = new HttpEntity<>(form, headers);
        ResponseObject responseObject = restTemplate.postForObject(applicationConfig.getPaymentUrl() + CREATE_PAYMENT,
                entity, ResponseObject.class);

        if (responseObject == null || responseObject.getData() == null) {
            log.error("Empty POST response from payment service");
        }
        Map<String, Object> data = mapper.convertValue(responseObject.getData(), Map.class);

        return data.get("rediectUrl").toString();
    }

    public List<PaymentGatewayView> getPaymentGateway(String token, String langCode) {
        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Type", "application/json");
        headers.add(applicationConfig.getTokenKey(), token);

        URI uri = UriComponentsBuilder.fromHttpUrl(applicationConfig.getPaymentUrl() + GET_PAYMENT_GATEWAY)
                .queryParam("langCode", langCode)
                .build()
                .encode()
                .toUri();

        ResponseObject responseObject = restTemplate.exchange(uri, HttpMethod.GET, new HttpEntity<Object>(headers), ResponseObject.class).getBody();

        if (responseObject != null && responseObject.getData() != null) {
            return mapper.convertValue(responseObject.getData(), new TypeReference<>() {});
        }

        return new ArrayList<>();
    }
}
