package com.nv.bookingservice.api.forms;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

/**
 * @author Tieppv
 * @date 11/15/2025 - 8:29 AM
 * Description:
 */
@Data
@SuppressWarnings("java:S1068")
@JsonIgnoreProperties(ignoreUnknown = true)
public class CancelOrderForm {
    private String langCode;
    private String orderCode;
    private String reason;
}
