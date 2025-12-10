package com.nv.bookingservice.infrastructure.proxy;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nv.bookingservice.api.forms.PaymentRequestForm;
import com.nv.bookingservice.api.view.ResponseObject;
import com.nv.bookingservice.infrastructure.config.ApplicationConfig;
import com.nv.bookingservice.infrastructure.constants.ErrorCode;
import com.nv.bookingservice.infrastructure.exception.NVException;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

/**
 * @author Tieppv
 * @date 6/9/2025 - 1:42 PM
 * Description:
 */
@Slf4j
@AllArgsConstructor
@Component
public class PaymentProxy {
    private final ApplicationConfig applicationConfig;

    private final RestTemplate restTemplate;

    public ResponseObject executeRequestPayment(PaymentRequestForm paymentRequestForm) {
        Map requestBody = new ObjectMapper().convertValue(paymentRequestForm, Map.class);

        ResponseObject response = null;
        try {
            response = restTemplate.postForEntity(applicationConfig.getPaymentMakeUrl(), requestBody, ResponseObject.class).getBody();
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            throw new NVException(ErrorCode.CAN_NOT_MAKE_PAYMENT_URL);
        }
        return response;
    }
}
