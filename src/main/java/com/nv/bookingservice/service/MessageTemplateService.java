package com.nv.bookingservice.service;

public interface MessageTemplateService {
    String messageTemplate(String code);

    public String getMessageTemplate(String code, String languageCode);
}
