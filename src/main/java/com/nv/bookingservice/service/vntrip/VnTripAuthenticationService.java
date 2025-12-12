package com.nv.bookingservice.service.vntrip;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.nv.bookingservice.api.view.ResponseObject;
import com.nv.bookingservice.infrastructure.config.ApplicationConfig;
import com.nv.bookingservice.infrastructure.vntrip.constants.ConstUrl;
import com.nv.bookingservice.infrastructure.vntrip.model.VnTripToken;
import com.nv.bookingservice.infrastructure.vntrip.payload.request.AuthenticationRequest;
import com.nv.bookingservice.infrastructure.vntrip.payload.response.AuthenticationResponse;
import jakarta.annotation.PostConstruct;
import lombok.AllArgsConstructor;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.core.env.Environment;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * @author Tieppv
 * @date 4/23/2025 - 2:53 PM
 * Description: Authentication service
 */
@Service
@AllArgsConstructor
public class VnTripAuthenticationService {
    private static final String TOKEN_KEY_PREFIX = "VNTRIP_TOKEN:";
    private static final String LOCK_KEY_PREFIX = "REFRESH_VNTRIP_TOKEN_LOCK:";

    private final ExecuteRequestService executeRequestService;
    private final Environment env;
    private final RedisTemplate redisTemplate;
    private final RedissonClient redissonClient;
    private ObjectMapper mapper;
    private final ApplicationConfig applicationConfig;

    @PostConstruct
    public void initMapper() {
        this.mapper = new ObjectMapper();
        this.mapper.registerModule(new JavaTimeModule());
        this.mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    }

    public AuthenticationResponse fetchInitialToken() {
        ResponseEntity<ResponseObject> response = executeRequestService
                .executeGetRequest(applicationConfig.getExternalApiUrl() + ConstUrl.AUTHENTICATION,
                         null, ResponseObject.class);
        assert response.getBody() != null;
        return mapper.convertValue(response.getBody().getData(), AuthenticationResponse.class);
    }

    public AuthenticationResponse refresh(String refreshToken) {
        ResponseEntity<ResponseObject> response = executeRequestService
                .executeGetRequest(applicationConfig.getExternalApiUrl() + ConstUrl.AUTHENTICATION_REFRESH_TOKEN +
                                "?refreshToken=" + refreshToken, null, ResponseObject.class);
        assert response.getBody() != null;
        return mapper.convertValue(response.getBody().getData(), AuthenticationResponse.class);
    }

    public String getAccessToken(String clientId) {
        String redisKey = TOKEN_KEY_PREFIX + clientId;
        String lockKey = LOCK_KEY_PREFIX + clientId;

        VnTripToken token = readToken(redisKey);
        if (token != null && !token.isExpired()) {
            return token.getAccessToken();
        }

        RLock lock = redissonClient.getLock(lockKey);
        boolean locked = false;

        try {
            locked = lock.tryLock(10, 15, TimeUnit.SECONDS); // wait 10s, hold 15s
            if (locked) {
                VnTripToken latest = readToken(redisKey);

                if (latest == null) {
                    VnTripToken newToken = fetchInitialToken().toToken();
                    saveToken(redisKey, newToken);
                    return newToken.getAccessToken();
                }

                if (!latest.isExpired()) {
                    return latest.getAccessToken();
                }

                VnTripToken refreshed = refresh(latest.getRefreshToken()).toToken();
                saveToken(redisKey, refreshed);
                return refreshed.getAccessToken();
            } else {
                Thread.sleep(1000);
                VnTripToken retry = readToken(redisKey);
                if (retry != null && !retry.isExpired()) {
                    return retry.getAccessToken();
                }
                throw new IllegalStateException("Cannot get access token after waiting for refresh.");
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Thread interrupted during lock wait", e);
        } catch (Exception e) {
            throw new RuntimeException("VnTrip Token refresh failed", e);
        } finally {
            if (locked && lock.isHeldByCurrentThread()) {
                try {
                    lock.unlock();
                } catch (IllegalMonitorStateException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    private VnTripToken readToken(String redisKey) {
        try {
            String json = (String) redisTemplate.opsForValue().get(redisKey);
            if (json != null) {
                return mapper.readValue(json, VnTripToken.class);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    private void saveToken(String redisKey, VnTripToken token) {
        try {
            String json = mapper.writeValueAsString(token);
            Duration ttl = Duration.between(Instant.now(), token.getExpiresAt());
            redisTemplate.opsForValue().set(redisKey, json, ttl);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
