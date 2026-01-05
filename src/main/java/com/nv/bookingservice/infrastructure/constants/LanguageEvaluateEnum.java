package com.nv.bookingservice.infrastructure.constants;

import lombok.Getter;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

@Getter
public enum LanguageEvaluateEnum {
    POOR("data_files/posts_files/image/icon/bad.png", BigDecimal.valueOf(0), BigDecimal.valueOf(2), Map.of(
            "vi", "Kém",
            "en", "Bad",
            "zh", "坏的"
    )),
    AVERAGE("data_files/posts_files/image/icon/average.png", BigDecimal.valueOf(2), BigDecimal.valueOf(4), Map.of(
            "vi", "Trung bình",
            "en", "Average",
            "zh", "中等的"
    )),
    SATISFIED("data_files/posts_files/image/icon/smile.png", BigDecimal.valueOf(4), BigDecimal.valueOf(6), Map.of(
            "vi", "Hài lòng",
            "en", "Satisfy",
            "zh", "使满意"
    )),
    VERY_GOOD("data_files/posts_files/image/icon/good.png", BigDecimal.valueOf(6), BigDecimal.valueOf(8), Map.of(
            "vi", "Rất tốt",
            "en", "Very good",
            "zh", "非常好"
    )),
    EXCELLENT("data_files/posts_files/image/icon/excellent.png", BigDecimal.valueOf(8), BigDecimal.valueOf(10), Map.of(
            "vi", "Tuyệt vời",
            "en", "Excellent",
            "zh", "出色的"
    ));

    private final BigDecimal min;
    private final BigDecimal max;
    private final Map<String, String> translations;
    private final String icon;

    LanguageEvaluateEnum(String icon, BigDecimal min, BigDecimal max, Map<String, String> translations) {
        this.min = min;
        this.max = max;
        this.translations = translations;
        this.icon = icon;
    }

    public static String getTextByScore(BigDecimal score, String langCode) {
        for (LanguageEvaluateEnum level : values()) {
            if (score.compareTo(level.min) >= 0 && score.compareTo(level.max) <= 0) {
                return level.translations.getOrDefault(langCode, level.translations.get("en"));
            }
        }
        return "";
    }

    public static Map<String, Object> getLanguageEvaluate(BigDecimal score, String langCode) {
        for (LanguageEvaluateEnum level : values()) {
            if (score.compareTo(level.min) >= 0 && score.compareTo(level.max) <= 0) {
                Map<String, Object> result = new HashMap<>();
                result.put("text", level.translations.getOrDefault(langCode, level.translations.get("en")));
                result.put("icon", level.getIcon());
                return result;
            }
        }
        return Collections.emptyMap();
    }
}
