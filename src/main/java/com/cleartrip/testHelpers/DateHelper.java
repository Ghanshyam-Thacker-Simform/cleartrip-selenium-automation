package com.cleartrip.testHelpers;

import java.time.*;
import java.time.format.*;
import java.util.*;

public final class DateHelper {
    public static final DateTimeFormatter URL_DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    public static final DateTimeFormatter CALENDAR_DAY = DateTimeFormatter.ofPattern("EEE MMM dd yyyy", Locale.ENGLISH);
    public static final DateTimeFormatter DATE_TAB = DateTimeFormatter.ofPattern("EEE, dd MMM", Locale.ENGLISH);

    public static final DateTimeFormatter HOTEL_HEADER = DateTimeFormatter.ofPattern("d MMM''yy", Locale.ENGLISH);

    private DateHelper() {}

    public static LocalDate daysFromToday(int days) {
        return LocalDate.now().plusDays(days);
    }
}
