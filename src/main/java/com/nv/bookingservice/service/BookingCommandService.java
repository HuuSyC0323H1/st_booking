package com.nv.bookingservice.service;

import com.nv.bookingservice.infrastructure.constants.Constant;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Random;
import java.util.concurrent.TimeUnit;

@Service
public class BookingCommandService {

    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    private final Random random = new Random();

    public long doSomethingCommon() {
        return random.nextLong();
    }
    public Long generateSeed(HttpServletRequest request, Boolean isToken, Long userId, Pageable pageable) {
        String keyUser;
        long expireTime;

        if (Boolean.TRUE.equals(isToken)) {
            keyUser = Constant.ActionCode.USER_GET + userId;
            expireTime = 30;
        } else {
            String ip = getClientIp(request);
            String userAgent = request.getHeader("User-Agent");
            String combined = ip + "::" + userAgent;
            keyUser = Constant.ActionCode.DEVICE_GET + combined;
            expireTime = 2;
        }

        boolean isFirstPage = pageable.getPageNumber() == 0;
        boolean hasKey = Boolean.TRUE.equals(redisTemplate.hasKey(keyUser));
        Long numberRandom;

        if (isFirstPage) {
            if (hasKey) {
                redisTemplate.delete(keyUser);
            }
            numberRandom = doSomethingCommon();
        } else {
            if (hasKey) {
                numberRandom = (Long) redisTemplate.opsForValue().get(keyUser);
            } else {
                numberRandom = doSomethingCommon();
            }
        }

        if (!hasKey || isFirstPage) {
            redisTemplate.opsForValue().set(keyUser, numberRandom);
            redisTemplate.expire(keyUser, expireTime, TimeUnit.MINUTES);
        }

        return numberRandom;
    }

    public String getClientIp(HttpServletRequest request) {
        String xfHeader = request.getHeader("X-Forwarded-For");
        return xfHeader != null ? xfHeader.split(",")[0] : request.getRemoteAddr();
    }

    public void cacheOrderAwaitConfirm(String orderCode){
        long timestamp = System.currentTimeMillis();
        String redisKey = "AWAIT_CONFIRM:" + orderCode;
        redisTemplate.opsForValue().set(redisKey, String.valueOf(timestamp), 10, TimeUnit.MINUTES);
    }
}
