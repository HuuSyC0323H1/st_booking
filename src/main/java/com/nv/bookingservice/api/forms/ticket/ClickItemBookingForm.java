package com.nv.bookingservice.api.forms.ticket;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

/**
 * @author Tieppv
 * @date 11/12/2025 - 4:43 AM
 * Description:
 */
@Data
@SuppressWarnings("java:S1068")
@JsonIgnoreProperties(ignoreUnknown = true)
public class ClickItemBookingForm {
    private Long itemId;
    private String itemName;
    private Double defaultPrice;
    private String itemType;
}
