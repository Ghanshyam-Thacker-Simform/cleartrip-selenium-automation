package com.cleartrip.utils;

import java.time.LocalDate;

public final class DateUtils {
    private DateUtils() {}

    public static LocalDate daysFromToday(int days) { return LocalDate.now().plusDays(days); }
}
