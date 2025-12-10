package com.nv.bookingservice.service.vntrip;

import jakarta.annotation.PostConstruct;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.env.Environment;
import org.springframework.http.*;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.net.InetSocketAddress;
import java.net.Proxy;
import java.util.Map;

/**
 * @author Tieppv
 * @date 4/23/2025 - 3:55 PM
 * Description: Execute request HTTP to VNTRIP server
 */
@Slf4j
@Service
@AllArgsConstructor
public class ExecuteRequestService {
    private RestTemplate restTemplate;
    private final Environment env;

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
    }

    // POST Request
    public <T> ResponseEntity<T> executePostRequest(
            String url,
            Object requestBody,
            Map<String, String> headers,
            Class<T> responseType
    ) {
        HttpHeaders httpHeaders = new HttpHeaders();
        if (headers != null) {
            headers.forEach(httpHeaders::set);
        }
        httpHeaders.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<Object> request = new HttpEntity<>(requestBody, httpHeaders);
        return restTemplate.exchange(url, HttpMethod.POST, request, responseType);
    }

    // GET Request
    public <T> ResponseEntity<T> executeGetRequest(
            String url,
            Map<String, String> headers,
            Class<T> responseType
    ) {
        HttpHeaders httpHeaders = new HttpHeaders();
        if (headers != null) {
            headers.forEach(httpHeaders::set);
        }
        httpHeaders.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<Void> request = new HttpEntity<>(httpHeaders);
        return restTemplate.exchange(url, HttpMethod.GET, request, responseType);
    }
}
