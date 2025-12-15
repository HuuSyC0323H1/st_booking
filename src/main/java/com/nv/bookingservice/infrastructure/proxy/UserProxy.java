package com.nv.bookingservice.infrastructure.proxy;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nv.bookingservice.api.forms.RequestForm;
import com.nv.bookingservice.api.view.ResponseObject;
import com.nv.bookingservice.api.view.user.UserInfo;
import com.nv.bookingservice.infrastructure.config.ApplicationConfig;
import com.nv.bookingservice.repositories.UserRepository;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Repository;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Repository
@Slf4j
public class UserProxy implements UserRepository {

    @Resource
    private ApplicationConfig applicationConfig;

    @Resource
    private RestTemplate restTemplate;

    ObjectMapper mapper = new ObjectMapper();

    @Override
    public ResponseObject getInfo(String token) {
        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Type", "application/json");
        headers.add(applicationConfig.getTokenKey(), token);
        return restTemplate.exchange(applicationConfig.getGetInfoUrl(), HttpMethod.GET, new HttpEntity<Object>(headers), ResponseObject.class).getBody();
    }

    @Override
    public List<UserInfo> getUserId(List<Long> id) {
        RequestForm requestForm = new RequestForm();
        Map<String, Object> data = new HashMap<>();
        data.put("ids", id);
        requestForm.setData(data);
        ResponseObject body;
        try {
            body = restTemplate.postForObject(applicationConfig.getUserIdUrl(), requestForm, ResponseObject.class);
            if (body != null) {
                return mapper.convertValue(body.getData(), new TypeReference<>() {});
            }
        } catch (RestClientException ignored) {
        }
        return null;
    }
}
