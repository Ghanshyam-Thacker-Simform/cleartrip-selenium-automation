package com.cleartrip.testData;

import java.time.*;

/** A bus search: from, to and the journey date. */
public record BusTrip(String from, String to, LocalDate date) {

    public BusTrip reversed() {
        return new BusTrip(to, from, date);
    }
}
