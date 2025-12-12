package com.nv.bookingservice.infrastructure.ezcloud.payload.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * @author Tieppv
 * @date 10/20/2025 - 11:30 PM
 * Description:
 */
@SuppressWarnings("java:S1068")
@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
@ToString
public class EzCloudResponse {
    private Integer code;
    private Object data;
    private String message;

    public EzCloudResponse() {
    }

    public EzCloudResponse(Integer code, Object data, String message) {
        this.code = code;
        this.data = data;
        this.message = message;
    }
}
