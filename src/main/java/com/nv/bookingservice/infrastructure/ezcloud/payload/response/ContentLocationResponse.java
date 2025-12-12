package com.nv.bookingservice.infrastructure.ezcloud.payload.response;

import lombok.Data;

/**
 * @author Tieppv
 * @date 10/21/2025 - 4:46 AM
 * Description:
 */
@SuppressWarnings("java:S1068")
@Data
public class ContentLocationResponse {
    private Integer id;
    private Integer type;
    private Integer parent;
    private String name;
}
