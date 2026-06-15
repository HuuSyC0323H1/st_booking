package com.nv.bookingservice.utils;

import com.nv.bookingservice.infrastructure.constants.BookingOrderStatus;
import com.nv.bookingservice.infrastructure.constants.Constant;
import com.nv.bookingservice.infrastructure.constants.ErrorCode;
import com.nv.bookingservice.infrastructure.constants.PaymentStatus;
import com.nv.bookingservice.infrastructure.exception.NVException;
import org.apache.commons.lang3.StringUtils;
import org.jsoup.Jsoup;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.regex.Pattern;

public class ValidationUtils {

    private ValidationUtils() {}

    private static final Pattern pattern = Pattern.compile("^[\\p{L}0-9 ]+$");

    public static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

    public static boolean isEmpty( List<?> l) {
        return l == null || l.isEmpty();
    }

    public static void validateText(Integer status, String value, ErrorCode error, ErrorCode errorFormat, ErrorCode errorSize, Integer size, Boolean isName) {
        if (status != null && status > 0 && StringUtils.isEmpty(value)) {
            throw new NVException(error);
        }
        if (Boolean.TRUE.equals(isName)) validateFormatText(value, errorFormat);
        value = Jsoup.parse(value
                .replaceAll("(?i)<br\\s*/?>", "\n")
                .replaceAll("(?i)</p>", "\n")).text();
        if (size != null && value.trim().length() > size) {
            throw new NVException(errorSize);
        }
    }

    public static void validateFormatText(String value, ErrorCode errorCode) {
        if (StringUtils.isNotBlank(value)) {
            String trimmed = value.trim();

            if (!pattern.matcher(trimmed).matches()) {
                throw new NVException(errorCode);
            }
        }
    }


    public static void validateTime(Integer day, Integer night, Integer status) {
        if (status != null && status > 0) {
            validateNumber(day, ErrorCode.NOT_EMPTY);
            validateNumber(night, ErrorCode.NOT_EMPTY);
        }

        if (day != null && day < 1) {
            throw new NVException(ErrorCode.DAY_MIN_ONE);
        }

        if (night != null) {
            if (night < 0) {
                throw new NVException(ErrorCode.NIGHT_GTE_ONE);
            }
            if (day != null && night > day) {
                throw new NVException(ErrorCode.NIGHT_DAY);
            }
        }
    }

    public static void validateNumber(Integer value, ErrorCode error) {
        if (value == null) {
            throw new NVException(error);
        }
    }
    public static void validateStatus(Integer status, ErrorCode errorCode) {
        if (status == null) {
            throw new NVException(errorCode);
        }
    }
    public static void validateCancelPolicy(
            Integer status,
            Enum<?> cancelUnit,
            Integer cancelDuration,
            ErrorCode errorUnit,
            ErrorCode errorDuration
    ) {
        if (status != null && status > 0) {
            if (cancelUnit == null) {
                throw new NVException(errorUnit);
            }

            if (cancelDuration == null) {
                throw new NVException(errorDuration);
            }

            if (cancelDuration < 1) {
                throw new NVException(errorDuration);
            }
        }
    }

    public static <T> void validate(Integer status, List<T> t, ErrorCode errors, Integer size, ErrorCode errorCodeSize) {
        if (status != null && status > 0 && (t == null || t.isEmpty())) {
            throw new NVException(errors);
        }

        if (t != null && size != null && t.size() > size) {
            throw new NVException(errorCodeSize);
        }
    }

    public static void validateExpireCancel(String checkInDate, String cancelUnit, Integer cancelDuration, Integer paymentStatus, String orderStatus) {
        LocalDateTime now = LocalDateTime.now();
        LocalDate checkIn = LocalDate.parse(checkInDate, DateTimeFormatter.ofPattern(Constant.KeyAvailable.YYYY_MM_DD));

        LocalDateTime checkInDateTime = checkIn.atStartOfDay();
        LocalDateTime cancelDeadline = checkInDateTime;

        if ("DAY".equalsIgnoreCase(cancelUnit)) {
            cancelDeadline = checkInDateTime.minusDays(cancelDuration);
        } else if ("HOUR".equalsIgnoreCase(cancelUnit)) {
            cancelDeadline = checkInDateTime.minusHours(cancelDuration);
        }

        if (cancelDeadline.isBefore(now) && !paymentStatus.equals(PaymentStatus.PENDING.getValue())
                && !List.of(BookingOrderStatus.AWAIT_CONFIRM.getValue(), BookingOrderStatus.CONFIRM.getValue()).contains(orderStatus)) {
            throw new NVException(ErrorCode.CANCELLATION_POLICY_VIOLATION);
        }
    }
}
