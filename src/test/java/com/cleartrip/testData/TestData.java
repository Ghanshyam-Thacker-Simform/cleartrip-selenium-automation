package com.cleartrip.testData;

import com.fasterxml.jackson.databind.*;
import java.io.*;

/** Raw values from testData.json. Package-private: tests go through TestDataFactory. */
record TestData(FlightData flight, HotelData hotel, BusData bus) {

    record FlightData(String fromQuery, String fromCode, String toQuery, String toCode,
                             int departureDaysFromToday, String unknownAirport) {}

    record HotelData(String locationQuery, String locationOption, int checkInDaysFromToday) {}

    record BusData(String from, String to, int journeyDaysFromToday) {}

    private static TestData data;

    static synchronized TestData load() {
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
