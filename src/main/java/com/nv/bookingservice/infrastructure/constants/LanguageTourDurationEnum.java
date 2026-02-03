package com.nv.bookingservice.infrastructure.constants;

import lombok.Getter;

import java.util.Map;

@Getter
public enum LanguageTourDurationEnum implements LanguageText {
    IN_DAY(Map.of(
            "vi", "Trong ngày",
            "en", "During the day",
            "zh", "白天"
    )),
    LONG_DAYS(Map.of(
            "vi", "%s ngày %s đêm",
            "en", "%s days %s nights",
            "zh", "%s天%s夜"
    ));

    private final Map<String, String> translations;

    LanguageTourDurationEnum(Map<String, String> translations) {
        this.translations = translations;
    }

    public static String getText(LanguageText text, String langCode) {
        return text.getTextByLang(langCode);
    }
}
