package com.cleartrip.testHelpers;

public final class PriceHelper {
    private PriceHelper() {}

    public static int parse(String text) {
        return Integer.parseInt(text.replaceAll("[^0-9]", ""));
    }
}
