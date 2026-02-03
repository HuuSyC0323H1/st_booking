package com.nv.bookingservice.service.impl;

import com.nv.bookingservice.model.MessageTemplate;
import com.nv.bookingservice.repositories.MessageTemplateRepository;
import com.nv.bookingservice.service.MessageTemplateService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

@Service
public class MessageTemplateServiceImpl implements MessageTemplateService {

    @Resource
    MessageTemplateRepository messageTemplateRepository;

    @Override
    public String messageTemplate(String code) {
        return  messageTemplateRepository.messageCode(code);
    }

    @Override
    public String getMessageTemplate(String code, String languageCode) {
        return messageTemplateRepository.findByCodeAndLanguage(code, languageCode)
                .map(MessageTemplate::getMessage)
                .orElse("Hiện tại hệ thống đang bận, vui lòng quay lại sau!");
    }
}
