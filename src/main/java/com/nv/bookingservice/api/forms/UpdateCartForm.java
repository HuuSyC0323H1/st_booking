package com.nv.bookingservice.api.forms;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.util.Map;

/**
 * @author Tieppv
 * @date 11/1/2025 - 3:44 AM
 * Description:
 */
@SuppressWarnings("java:S1068")
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class UpdateCartForm {
    private String type;

    private String itemId;

    private String title;

    private Integer quantity;

    private Double price;

    private Map<String, Object> moreInfo;
}
