package com.nv.bookingservice.infrastructure.rabbitmq.message;

import lombok.Data;

@Data
public class UpdateRateMessage {
    private String contentId;
    private String contentType;
    private Integer postRate;
    private String commentId;
    private String countType;
    private String orderCode;
    private Integer type;
}
