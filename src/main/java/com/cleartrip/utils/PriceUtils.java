package com.cleartrip.utils;

public final class PriceUtils {
    private PriceUtils() {}

    /** "₹6,069" -> 6069 */
    public static int parse(String text) {
        String digits = text.replaceAll("[^0-9]", "");
        if (digits.isEmpty()) throw new IllegalArgumentException("No digits in price text: '" + text + "'");
        return Integer.parseInt(digits);
    }
}
