package com.nv.bookingservice.infrastructure.proxy;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nv.bookingservice.api.forms.RequestForm;
import com.nv.bookingservice.api.view.ResponseObject;
import com.nv.bookingservice.api.view.product.MerchantSearchData;
import com.nv.bookingservice.api.view.user.MerchantRes;
import com.nv.bookingservice.api.view.user.UserInfo;
import com.nv.bookingservice.api.view.user.UserMerchantInfoRes;
import com.nv.bookingservice.api.view.user.UsersInfoView;
import com.nv.bookingservice.infrastructure.config.ApplicationConfig;
import com.nv.bookingservice.infrastructure.constants.ErrorCode;
import com.nv.bookingservice.infrastructure.exception.NVException;
import com.nv.bookingservice.repositories.UserRepository;
import com.nv.bookingservice.service.MessageTemplateService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.stereotype.Repository;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.io.IOException;
import java.util.*;

@Repository
@Slf4j
public class UserProxy implements UserRepository {

    @Resource
    private ApplicationConfig applicationConfig;

    @Resource
    private RestTemplate restTemplate;

    @Resource
    private MessageTemplateService messageTemplateService;

    ObjectMapper mapper = new ObjectMapper();

    private static final String FIND_USER_VERIFY = "/sys/v1/user-system/account/detail/other-tool";
    private static final String FIND_USER_BY_LIST_UUID = "/sys/v1/user-system/account/admins";
    private static final String FIND_USER_BY_UUID = "/sys/v1/user-system/account/detail-merchant/{uuid}";
    private static final String SEARCH_MERCHANT_BY_NAME = "/api/v1/user-system/merchant/search";
    private static final String FIND_USER_ADMIN_TOOL = "/sys/v1/user-system/account/internal-admin-tool-tour";
    private static final String GET_INFO_USER_SYSTEM = "/sys/v1/user-system/account/by-uuid";
    private static final String GET_MERCHANT_BY_UUID = "/sys/v1/user-system/account/by-uuid-merchant";
    private static final String GET_MERCHANT_BY_UUID_STRUCTURE_USERINFOVIEW = "/sys/v1/user-system/account/by-uuid-view-merchant";

    private static final String GET_INFO_USER = "/api/v1/user/info";
    private static final String GET_INFO_USER_BY_IDS = "/sys/v1/user/getUserId";


    @Override
    public ResponseObject getInfo(String token) {
        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Type", "application/json");
        headers.add(applicationConfig.getTokenKey(), token);
        return restTemplate.exchange(applicationConfig.getUserUrl() + GET_INFO_USER, HttpMethod.GET, new HttpEntity<Object>(headers), ResponseObject.class).getBody();
    }

    @Override
    public List<UserInfo> getUserId(List<Long> id) {
        RequestForm requestForm = new RequestForm();
        Map<String, Object> data = new HashMap<>();
        data.put("ids", id);
        requestForm.setData(data);
        ResponseObject body;
        try {
            body = restTemplate.postForObject(applicationConfig.getSysUserUrl() + GET_INFO_USER_BY_IDS, requestForm, ResponseObject.class);
            if (body != null) {
                return mapper.convertValue(body.getData(), new TypeReference<>() {
                });
            }
        } catch (RestClientException e) {
            log.info(e.getMessage());
        }
        return Collections.emptyList();
    }

    @Override
    public ResponseObject findUser(String token, HttpServletResponse response) throws IOException {
        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Type", "application/json");
        headers.add("tool", applicationConfig.getToolConfig());
        headers.add("Authorization", "Bearer " + token);
        try {
            ResponseEntity<ResponseObject> responseEntity = restTemplate.exchange(applicationConfig.getInternalUrl() + FIND_USER_VERIFY, HttpMethod.GET, new HttpEntity<>(headers), ResponseObject.class);
            if (responseEntity.getStatusCode() == HttpStatus.OK) {
                return responseEntity.getBody();
            }
            return null;
        } catch (HttpClientErrorException | HttpServerErrorException ex) {
            ResponseObject error = mapper.readValue(ex.getResponseBodyAsString(), ResponseObject.class);
            String message;
            String code = error.getErrorCode();
            int value = 401;
            if (code != null) {
                if (code.matches(".*[a-z].*")) {
                    code = ErrorCode.TOKEN_INVALID.toString();
                    value = ex.getStatusCode().value();
                } else if (code.equals(ErrorCode.LOCK_ACCOUNT_MERCHANT.toString())) {
                    value = 403;
                    response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                }
            } else {
                code = ErrorCode.TOKEN_INVALID.toString();
            }
            message = messageTemplateService.getMessageTemplate(code, "vi");
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("""
            {
              "code": "%s",
              "errorCode": "%s",
              "message": "%s",
            }
            """.formatted(value, code, message));
            return null;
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
    public MerchantSearchData searchMerchantByName(
            String name,
            int page,
            int size
    ) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.add("tool", applicationConfig.getToolConfig());

        HttpEntity<Void> request = new HttpEntity<>(headers);

        try {
            String url = applicationConfig.getInternalUrl()
                    + SEARCH_MERCHANT_BY_NAME
                    + "?name={name}&page={page}&size={size}";

            ResponseEntity<ResponseObject> response =
                    restTemplate.exchange(
                            url,
                            HttpMethod.GET,
                            request,
                            ResponseObject.class,
                            name,
                            page,
                            size
                    );

            if (response.getStatusCode() == HttpStatus.OK
                    && response.getBody() != null
                    && response.getBody().getData() != null) {

                return mapper.convertValue(
                        response.getBody().getData(),
                        MerchantSearchData.class
                );
            }
        } catch (Exception e) {
            log.error("Search merchant by name [{}] error: {}", name, e.getMessage());
        }

        return null;
    }


    public List<UsersInfoView> getUsers(List<String> ids) {
        HttpHeaders headers = new HttpHeaders();
        HttpEntity<List<String>> request = new HttpEntity<>(ids, headers);
        try {
            ResponseEntity<ResponseObject> responseEntity =
                    restTemplate.exchange(
                            applicationConfig.getInternalUrl() + GET_INFO_USER_SYSTEM,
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

    public List<UsersInfoView> getMerchantStructureUsersInfoView(List<String> ids) {
        HttpHeaders headers = new HttpHeaders();
        HttpEntity<List<String>> request = new HttpEntity<>(ids, headers);
        try {
            ResponseEntity<ResponseObject> responseEntity =
                    restTemplate.exchange(
                            applicationConfig.getInternalUrl() + GET_MERCHANT_BY_UUID_STRUCTURE_USERINFOVIEW,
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

    public List<UsersInfoView> getStructureUsersInfoView(List<String> ids) {
        HttpHeaders headers = new HttpHeaders();
        HttpEntity<List<String>> request = new HttpEntity<>(ids, headers);
        try {
            ResponseEntity<ResponseObject> responseEntity =
                    restTemplate.exchange(
                            applicationConfig.getInternalUrl() + GET_INFO_USER_SYSTEM,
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

    public List<MerchantRes> getMerchantByUUid(List<String> ids) {
        HttpHeaders headers = new HttpHeaders();
        HttpEntity<List<String>> request = new HttpEntity<>(ids, headers);
        try {
            ResponseEntity<ResponseObject> responseEntity =
                    restTemplate.exchange(
                            applicationConfig.getInternalUrl() + GET_MERCHANT_BY_UUID,
                            HttpMethod.POST,
                            request,
                            ResponseObject.class
                    );


            if (responseEntity.getStatusCode() == HttpStatus.OK) {
                ResponseObject body = responseEntity.getBody();
                if (body != null) {
                    return mapper.convertValue(body.getData(), new TypeReference<>() {});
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
