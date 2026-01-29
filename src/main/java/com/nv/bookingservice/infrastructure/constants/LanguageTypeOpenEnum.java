package com.nv.bookingservice.infrastructure.constants;

import lombok.Getter;

import java.util.Map;

@Getter
public enum LanguageTypeOpenEnum implements ScoreLanguageText {
    CLOSE(Map.of(
            "vi", "Đóng cửa",
            "en", "Closes",
            "zh", "关闭"
    )),
    OPEN(Map.of(
            "vi", "Mở cửa",
            "en", "Open",
            "zh", "打开"
    )),
    CLOSE_COLOR(Map.of(
            "CLOSE", "#ff0000"
    )),
    OPEN_COLOR(Map.of(
            "OPEN", "#2FB350"
    ));
    private final Map<String, String> translations;

    LanguageTypeOpenEnum(Map<String, String> translations) {
        this.translations = translations;
    }

    public static String getTextByScore(ScoreLanguageText text, String langCode) {
        return text.getTextByLang(langCode);
    }

    public static String getColor(ScoreLanguageText text, String type) {
        return text.getTranslations().get(type);
    }
}
