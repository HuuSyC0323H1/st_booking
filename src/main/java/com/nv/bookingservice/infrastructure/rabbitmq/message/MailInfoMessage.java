package com.nv.bookingservice.infrastructure.rabbitmq.message;

import lombok.Data;
import lombok.extern.slf4j.Slf4j;

import java.io.Serializable;
import java.util.Map;

@Data
@Slf4j
@SuppressWarnings("java:S1948")
public class MailInfoMessage {

    private String type;

    private Map<String, Object> data;
//    private static final ObjectMapper MAPPER = new ObjectMapper()
//            .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
//
//    public <T> T convertToObject(Class<T> clazz) {
//        Gson gson = new Gson();
//        try {
//            return MAPPER.readValue(gson.toJson(data), clazz);
//        } catch (Exception e) {
//            log.error(e.getMessage(), e);
//            return null;
//        }
//    }
}
