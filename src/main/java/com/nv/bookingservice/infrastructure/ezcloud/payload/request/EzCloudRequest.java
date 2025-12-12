package com.nv.bookingservice.infrastructure.ezcloud.payload.request;

import lombok.Data;

import java.util.Map;

/**
 * @author Tieppv
 * @date 12/12/2025 - 4:27 PM
 * Description:
 */
@SuppressWarnings("java:S1068")
@Data
public class EzCloudRequest {
    private String path;
    private Map<String, Object> body;
}
