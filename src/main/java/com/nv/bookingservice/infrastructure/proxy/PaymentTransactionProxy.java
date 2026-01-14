package com.nv.bookingservice.infrastructure.proxy;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nv.bookingservice.api.view.PaymentTransactionView;
import com.nv.bookingservice.api.view.ResponseObject;
import com.nv.bookingservice.infrastructure.config.ApplicationConfig;
import com.nv.bookingservice.repositories.nosql.PaymentTransactionRepository;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Repository;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

/**
 * @author Tieppv
 * @date 6/3/2025 - 5:02 PM
 * Description:
 */
@Repository
@AllArgsConstructor
public class PaymentTransactionProxy implements PaymentTransactionRepository {
    private final ApplicationConfig applicationConfig;

    private final RestTemplate restTemplate;

    private static final String GET_DETAIL_PAYMENT = "/sys/v1/payment/transaction/get-detail";

    @Override
    public PaymentTransactionView getDetailPaymentTransaction(String token, String orderId) {
        ObjectMapper mapper = new ObjectMapper();

        UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(applicationConfig.getPaymentUrl() + GET_DETAIL_PAYMENT)
                .queryParam("orderId", orderId);

        HttpHeaders headers = new HttpHeaders();

        headers.add("Content-Type", "application/json");
        headers.add("NVTRAVEL-TOKEN", token);

        ResponseObject responseObject = restTemplate.exchange(builder.toUriString(), HttpMethod.GET,
                new HttpEntity<Object>(headers), ResponseObject.class).getBody();

        if (responseObject != null) {
            mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
            return mapper.convertValue(responseObject.getData(), new TypeReference<>() {});
        }

        return null;
    }
}
