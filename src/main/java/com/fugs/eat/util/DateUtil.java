package com.fugs.eat.util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

/**
 * 日期工具：统一格式，避免各处 new SimpleDateFormat。
 */
public final class DateUtil {

    public static final DateTimeFormatter DATE_TIME =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    public static final DateTimeFormatter DATE =
            DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private DateUtil() {
    }

    public static String format(LocalDateTime time) {
        return time == null ? null : DATE_TIME.format(time);
    }

    public static String formatDate(LocalDate date) {
        return date == null ? null : DATE.format(date);
    }

    public static LocalDateTime parseDateTime(String text) {
        return text == null || text.trim().isEmpty() ? null : LocalDateTime.parse(text, DATE_TIME);
    }

    public static LocalDate parseDate(String text) {
        return text == null || text.trim().isEmpty() ? null : LocalDate.parse(text, DATE);
    }

    public static long daysBetween(LocalDate start, LocalDate end) {
        return ChronoUnit.DAYS.between(start, end);
    }

    public static LocalDateTime startOfDay(LocalDate date) {
        return date == null ? null : date.atStartOfDay();
    }
}
