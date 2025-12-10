package com.nv.bookingservice.infrastructure.security;

import com.nv.bookingservice.api.forms.RequestForm;
import com.nv.bookingservice.infrastructure.constants.ErrorCode;
import com.nv.bookingservice.infrastructure.exception.NVException;
import com.nv.bookingservice.utils.SecurityUtils;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.PropertySource;
import org.springframework.stereotype.Component;

/**
 * @author NV-Dev
 */
@Slf4j
@Component
@PropertySource("classpath:application.properties")
@ConfigurationProperties
@Setter
@Getter
public class ServletValidator {
    @Value("${chesumPrivateKey}")
    private String checksumPrivateKey;

    public void validate(RequestForm req) {
        verifyChecksum(req);
    }

    private void verifyChecksum(RequestForm req) {
        String requestId = req.getRequestId();

        String hashChecksum = String.join("|", requestId, checksumPrivateKey);
//        String hashData = new Gson().toJson(req.getData()) + "|" + hashChecksum;
        String hashData = hashChecksum;

        String checkSum = SecurityUtils.Sha256(hashData);
        log.info("{}", checkSum);
        if (!req.getChecksum().equals(checkSum)) {
            throw new NVException(ErrorCode.CHECKSUM_INVALID);
        }
    }
}
