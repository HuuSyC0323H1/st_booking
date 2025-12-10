package com.nv.bookingservice.infrastructure.vntrip.payload.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/**
 * @author Tieppv
 * @date 4/23/2025 - 4:31 PM
 * Description: RedirectURL body response
 */
@Data
public class RedirectURLResponse {
    @JsonProperty("status")
    private String status;

    @JsonProperty("message")
    private String message;

    @JsonProperty("data")
    private String data;
}
