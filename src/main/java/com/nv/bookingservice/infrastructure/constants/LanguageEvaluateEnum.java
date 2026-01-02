package com.nv.bookingservice.infrastructure.constants;

import lombok.Getter;

import java.math.BigDecimal;
import java.util.Map;

@Getter
public enum LanguageEvaluateEnum {
    POOR(BigDecimal.valueOf(0), BigDecimal.valueOf(2), Map.of(
            "vi", "Kém",
            "en", "Bad",
            "zh", "坏的"
    )),
    AVERAGE(BigDecimal.valueOf(2), BigDecimal.valueOf(4), Map.of(
            "vi", "Trung bình",
            "en", "Average",
            "zh", "中等的"
    )),
    SATISFIED(BigDecimal.valueOf(4), BigDecimal.valueOf(6), Map.of(
            "vi", "Hài lòng",
            "en", "Satisfy",
            "zh", "使满意"
    )),
    VERY_GOOD(BigDecimal.valueOf(6), BigDecimal.valueOf(8), Map.of(
            "vi", "Rất tốt",
            "en", "Very good",
            "zh", "非常好"
    )),
    EXCELLENT(BigDecimal.valueOf(8), BigDecimal.valueOf(10), Map.of(
            "vi", "Tuyệt vời",
            "en", "Excellent",
            "zh", "出色的"
    ));

    private final BigDecimal min;
    private final BigDecimal max;
    private final Map<String, String> translations;

    LanguageEvaluateEnum(BigDecimal min, BigDecimal max, Map<String, String> translations) {
        this.min = min;
        this.max = max;
        this.translations = translations;
    }

    public static String getTextByScore(BigDecimal score, String langCode) {
        for (LanguageEvaluateEnum level : values()) {
            if (score.compareTo(level.min) >= 0 && score.compareTo(level.max) <= 0) {
                return level.translations.getOrDefault(langCode, level.translations.get("en"));
            }
        }
        return "";
    }
}
