package com.nv.bookingservice.infrastructure.proxy;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nv.bookingservice.api.forms.RequestForm;
import com.nv.bookingservice.api.view.ResponseObject;
import com.nv.bookingservice.api.view.user.UserInfo;
import com.nv.bookingservice.api.view.user.UserMerchantInfoRes;
import com.nv.bookingservice.api.view.user.UsersInfoView;
import com.nv.bookingservice.infrastructure.config.ApplicationConfig;
import com.nv.bookingservice.infrastructure.constants.ErrorCode;
import com.nv.bookingservice.infrastructure.exception.NVException;
import com.nv.bookingservice.repositories.UserRepository;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.stereotype.Repository;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.Collections;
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

    private static final String FIND_USER_VERIFY = "/sys/v1/user-system/account/detail/other-tool";
    private static final String FIND_USER_BY_LIST_UUID = "/sys/v1/user-system/account/admins";
    private static final String FIND_USER_BY_UUID = "/sys/v1/user-system/account/detail-merchant/{uuid}";
    private static final String FIND_USER_ADMIN_TOOL = "/sys/v1/user-system/account/internal-admin-tool-tour";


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
                return mapper.convertValue(body.getData(), new TypeReference<>() {
                });
            }
        } catch (RestClientException ignored) {
        }
        return Collections.emptyList();
    }

    @Override
    public ResponseObject findUser(String token) {
        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Type", "application/json");
        headers.add("tool", applicationConfig.getToolConfig());
        headers.add("Authorization", "Bearer " + token);
        try {
            ResponseEntity<ResponseObject> responseEntity = restTemplate.exchange(applicationConfig.getInternalUrl() + FIND_USER_VERIFY, HttpMethod.GET, new HttpEntity<>(headers), ResponseObject.class);
            if (responseEntity.getStatusCode() == HttpStatus.OK) {
                return responseEntity.getBody();
            } else {
                throw new NVException(ErrorCode.SC_UNAUTHORIZED);
            }
        } catch (Exception e) {
            throw new NVException(e.getMessage());
        }
    }
    public UserMerchantInfoRes getUserByUuid(String uuid) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.add("tool", applicationConfig.getToolConfig());

        HttpEntity<Void> request = new HttpEntity<>(headers);

        try {
            ResponseEntity<ResponseObject> response =
                    restTemplate.exchange(
                            applicationConfig.getInternalUrl() + FIND_USER_BY_UUID,
                            HttpMethod.GET,
                            request,
                            ResponseObject.class,
                            uuid
                    );

            if (response.getStatusCode() == HttpStatus.OK
                    && response.getBody() != null
                    && response.getBody().getData() != null) {

                return mapper.convertValue(
                        response.getBody().getData(),
                        UserMerchantInfoRes.class
                );
            }
        } catch (Exception e) {
            log.error("Get merchant by uuid {} error: {}", uuid, e.getMessage());
        }

        throw new NVException(ErrorCode.USER_NOT_FOUND);
    }

    public List<UsersInfoView> getUsers(List<String> ids) {
        HttpHeaders headers = new HttpHeaders();
        HttpEntity<List<String>> request = new HttpEntity<>(ids, headers);
        try {
            ResponseEntity<ResponseObject> responseEntity =
                    restTemplate.exchange(
                            applicationConfig.getUsersInfoUrl(),
                            HttpMethod.POST,
                            request,
                            ResponseObject.class
                    );


            if (responseEntity.getStatusCode() == HttpStatus.OK) {
                ResponseObject body = responseEntity.getBody();
                if (body != null) {
                    return mapper.convertValue(body.getData(), new TypeReference<>() {
                    });
                }
            }
        } catch (Exception e) {
            throw new NVException(e.getMessage());
        }
        return Collections.emptyList();
    }

    @Override
    public List<UserInfo> getUserAdmin(String token) {
        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Type", "application/json");
        headers.add("tool", applicationConfig.getToolConfig());
        headers.add("Authorization", "Bearer " + token);
        try {
            ResponseEntity<ResponseObject> responseEntity = restTemplate.exchange(applicationConfig.getInternalUrl() + FIND_USER_BY_LIST_UUID, HttpMethod.GET, new HttpEntity<>(headers), ResponseObject.class);
            if (responseEntity.getStatusCode() == HttpStatus.OK) {
                ResponseObject responseObject = responseEntity.getBody();
                if (responseObject != null) {
                    return mapper.convertValue(responseObject.getData(), new TypeReference<>() {
                    });
                }
            }
        } catch (Exception e) {
            log.error(e.getMessage());
        }
        return List.of();
    }

    public List<UserMerchantInfoRes> getUserAdmin() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<Void> request = new HttpEntity<>(headers);

        try {
            ResponseEntity<ResponseObject> response =
                    restTemplate.exchange(
                            applicationConfig.getInternalUrl() + FIND_USER_ADMIN_TOOL,
                            HttpMethod.GET,
                            request,
                            ResponseObject.class
                    );

            if (response.getStatusCode() == HttpStatus.OK
                    && response.getBody() != null
                    && response.getBody().getData() != null) {

                return mapper.convertValue(
                        response.getBody().getData(),
                        new TypeReference<>() {}
                );
            }
        } catch (Exception e) {
            log.error("Get merchant by uuid {} error: {}", e.getMessage());
        }

        throw new NVException(ErrorCode.USER_NOT_FOUND);
    }
}
