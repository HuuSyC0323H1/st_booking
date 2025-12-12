package com.nv.bookingservice.service;

public interface MessageTemplateService {
    String messageTemplate(String code);

    String getMessageTemplate(String code, String languageCode);
}
