package com.nv.bookingservice.infrastructure.rabbitmq.message;

import lombok.Data;

/**
 * @author Tieppv
 * @date 11/3/2025 - 10:34 AM
 * Description:
 */
@SuppressWarnings("java:S1068")
@Data
public class SendMailMessage {
    private String type;
    private String to;
    private String subject;
    private String htmlContent;
}
