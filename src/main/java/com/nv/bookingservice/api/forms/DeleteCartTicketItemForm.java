package com.nv.bookingservice.api.forms;

import lombok.Data;

/**
 * @author Tieppv
 * @date 11/24/2025 - 1:43 PM
 * Description:
 */
@SuppressWarnings("java:S1068")
@Data
public class DeleteCartTicketItemForm {
    private String itemId;
    private String serviceGroupId;
}
