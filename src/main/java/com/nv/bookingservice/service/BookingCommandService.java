package com.nv.bookingservice.service;

import com.nv.bookingservice.infrastructure.constants.Constant;
import com.nv.bookingservice.repositories.nosql.RefundRequestRepository;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Objects;
import java.util.Random;
import java.util.concurrent.TimeUnit;

@Service
public class BookingCommandService {

    @Resource
    private RedisTemplate<String, Object> redisTemplate;
    @Resource
    private RefundRequestRepository refundRequestRepository;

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

    public String generateRefundRequestCode() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("ddMMyy");
        String datePart = LocalDate.now().format(formatter);

        // Tìm code lớn nhất trong ngày
        String latestCode =
                refundRequestRepository.findTopByRequestCodeRegexOrderByRequestCodeDesc(
                        "^TTKH_" + datePart + "_\\d{5}$"
                );

        int nextNumber = 1;

        if (latestCode != null) {

            String[] parts = latestCode.split("_");

            if (parts.length == 3) {
                nextNumber = Integer.parseInt(parts[2]) + 1;
            }
        }

        if (nextNumber > 99999) {
            throw new RuntimeException("Đã vượt quá giới hạn mã trong ngày");
        }

        String newCode;

        do {
            String sequence = String.format("%05d", nextNumber);

            newCode = "TTKH" + "_" + datePart + "_" + sequence;

            nextNumber++;

        } while (refundRequestRepository.existsByRequestCode(newCode));

        return newCode;
    }

    public record Key(Long id, String field) {

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Key(Long id1, String field1))) return false;
            return Objects.equals(id, id1)
                    && Objects.equals(field, field1);
        }

    }
}
