package com.nv.bookingservice.infrastructure.ezcloud.payload.request;

import lombok.Data;

/**
 * @author Tieppv
 * @date 10/23/2025 - 4:38 AM
 * Description:
 */
@SuppressWarnings("java:S1068")
@Data
public class HandleResultRequest {
    private String event;
    private Object data;
}
