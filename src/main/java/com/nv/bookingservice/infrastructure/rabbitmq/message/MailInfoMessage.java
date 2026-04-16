package com.nv.bookingservice.infrastructure.rabbitmq.message;

import lombok.Data;
import lombok.extern.slf4j.Slf4j;

import java.util.Map;

@Data
@Slf4j
@SuppressWarnings("java:S1948")
public class MailInfoMessage {

    private String type;

    private Map<String, Object> data;
}
