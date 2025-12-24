package com.nv.bookingservice.infrastructure.config;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "thread.pool")
@Data
public class ThreadPoolProperties {
    @JsonProperty
    private Integer sizeMin;
    @JsonProperty
    private Integer sizeMax;
    @JsonProperty
    private Long keepAlive;
    @JsonProperty
    private Integer capacity;
    @JsonProperty
    private String threadName;
}
