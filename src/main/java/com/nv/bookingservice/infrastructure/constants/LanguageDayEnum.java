package com.nv.bookingservice.infrastructure.constants;

import lombok.Getter;
import org.apache.commons.lang3.StringUtils;

import java.util.Map;

@Getter
public enum LanguageDayEnum {

    MON("MON", Map.of(
            "vi", "Thứ Hai",
            "en", "Monday",
            "zh", "星期一"
    )),
    TUE("TUE", Map.of(
            "vi", "Thứ 3",
            "en", "Tuesday",
            "zh", "星期二"
    )),
    WED("WED", Map.of(
            "vi", "Thứ 4",
            "en", "Wednesday",
            "zh", "星期三"
    )),
    THU("THU", Map.of(
            "vi", "Thứ 5",
            "en", "Thursday",
            "zh", "星期四"
    )),
    FRI("FRI", Map.of(
            "vi", "Thứ 6",
            "en", "Friday",
            "zh", "星期五"
    )),
    SAT("SAT", Map.of(
            "vi", "Thứ 7",
            "en", "Saturday",
            "zh", "星期六"
    )),
    SUN("SUN", Map.of(
            "vi", "Chủ nhật",
            "en", "Sunday",
            "zh", "星期日"
    ));

    private final Map<String, String> translations;
    private final String day;

    LanguageDayEnum(String day, Map<String, String> translations) {
        this.day = day;
        this.translations = translations;
    }

    public static String getLanguageDay(String day, String langCode) {
        for (LanguageDayEnum level : values()) {
            if (StringUtils.isNotBlank(day) && day.equalsIgnoreCase(level.day)) {
                return level.translations.getOrDefault(langCode, level.translations.get("en"));
            }
        }
        return "";
    }
}
