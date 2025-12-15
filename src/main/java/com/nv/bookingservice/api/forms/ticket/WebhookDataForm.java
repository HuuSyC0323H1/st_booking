package com.nv.bookingservice.api.forms.ticket;

import lombok.Getter;
import lombok.Setter;

/**
 * @author Tieppv
 * @date 11/28/2025 - 10:20 AM
 * Description:
 */
@SuppressWarnings("java:S1068")
@Getter
@Setter
public class WebhookDataForm {
    private String bookingCode;
    private String hashCode;
}
