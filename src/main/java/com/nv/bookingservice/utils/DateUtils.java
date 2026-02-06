package com.nv.bookingservice.utils;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Calendar;

/**
 * @author tungvd
 */
public class DateUtils {

    private DateUtils() {}

    private static final DateTimeFormatter DD_MM_YYYY =
            DateTimeFormatter.ofPattern("dd-MM-yyyy");

    public static Timestamp addDays(Timestamp date, int days) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        cal.add(Calendar.DATE, days); //minus number would decrement the days
        return new Timestamp(cal.getTime().getTime());

    }

    public static String formatToDdMMYYYY(LocalDateTime dateTime) {
        return dateTime == null
                ? ""
                : dateTime.format(DD_MM_YYYY);
    }

    public static LocalDateTime formatToStartOfDay(String dateString) {
        if (dateString == null || dateString.isEmpty()) {
            return null;
        }
        return LocalDate.parse(dateString, DD_MM_YYYY).atStartOfDay();
    }

    public static LocalDateTime formatToEndOfDay(String dateString) {
        if (dateString == null || dateString.isEmpty()) {
            return null;
        }
        return LocalDate.parse(dateString, DD_MM_YYYY).atTime(23, 59, 59);
    }
}
