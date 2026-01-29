package com.nv.bookingservice.infrastructure.constants;

import java.util.Map;

public interface ScoreLanguageText {
    Map<String, String> getTranslations();

    default String getTextByLang(String langCode) {
        if (langCode != null && !langCode.trim().isEmpty()) {
            return getTranslations().getOrDefault(langCode, getTranslations().get("vi"));
        }
        return "";
    }
}
