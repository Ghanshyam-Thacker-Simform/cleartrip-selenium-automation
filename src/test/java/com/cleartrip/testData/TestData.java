package com.cleartrip.testData;

import com.fasterxml.jackson.databind.*;
import java.io.*;

public record TestData(FlightData flight, HotelData hotel, BusData bus) {

    public record FlightData(String fromQuery, String fromCode, String toQuery, String toCode,
                             int departureDaysFromToday, int returnDaysFromToday) {}

    public record HotelData(String locationQuery, String locationOption, int checkInDaysFromToday) {}

    public record BusData(String from, String to, int journeyDaysFromToday) {}

    private static TestData data;

    public static synchronized TestData load() {
        if (data == null) {
            try (InputStream in = TestData.class.getResourceAsStream("/testData/testData.json")) {
                data = new ObjectMapper().readValue(in, TestData.class);
            } catch (IOException e) {
                throw new IllegalStateException("Cannot read testData.json", e);
            }
        }
        return data;
    }
}
