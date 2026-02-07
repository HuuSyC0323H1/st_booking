package com.nv.bookingservice.infrastructure.rabbitmq.message;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.Gson;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;

@Data
@Slf4j
@JsonIgnoreProperties(ignoreUnknown = true)
public class SentripNotifiMessage {

    private String notificationType;
    private String info;

    private Object data;
    private static final ObjectMapper MAPPER = new ObjectMapper()
            .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);

    public <T> T convertToObject(Class<T> clazz) {
        Gson gson = new Gson();
        try {
            return MAPPER.readValue(gson.toJson(data), clazz);
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            return null;
        }
    }


}
