package com.nv.bookingservice.utils;

import java.sql.Timestamp;
import java.util.Calendar;

/**
 * @author tungvd
 */
public class DateUtils {
    public static Timestamp addDays(Timestamp date, int days) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        cal.add(Calendar.DATE, days); //minus number would decrement the days
        return new Timestamp(cal.getTime().getTime());

    }
}
