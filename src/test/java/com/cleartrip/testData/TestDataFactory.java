package com.cleartrip.testData;

import com.cleartrip.testData.TestData.*;
import java.time.*;

import static com.cleartrip.testHelpers.DateHelper.*;

/**
 * The one place tests get their data from. Cities and day offsets come from testData.json;
 * the factory turns them into ready-to-use searches with real dates counted from today.
 */
public final class TestDataFactory {
    private static final TestData DEFAULTS = TestData.load();

    private TestDataFactory() {}

    public static HotelStay oneNightStay() {
        return hotelStay(1, 1, 2);
    }

    public static HotelStay twoRoomStay() {
        return hotelStay(3, 2, 4);
    }

    public static HotelStay hotelStay(int nights, int rooms, int adults) {
        HotelData hotel = DEFAULTS.hotel();
        LocalDate checkIn = daysFromToday(hotel.checkInDaysFromToday());
        return new HotelStay(hotel.locationQuery(), hotel.locationOption(), checkIn, checkIn.plusDays(nights), rooms, adults);
    }

    public static BusTrip busTrip() {
        BusData bus = DEFAULTS.bus();
        return new BusTrip(bus.from(), bus.to(), daysFromToday(bus.journeyDaysFromToday()));
    }

    /** Invalid on purpose: leaves from and goes to the same city. */
    public static BusTrip sameCityBusTrip() {
        BusTrip trip = busTrip();
        return new BusTrip(trip.from(), trip.from(), trip.date());
    }

    public static FlightTrip flightTrip() {
        FlightData flight = DEFAULTS.flight();
        return new FlightTrip(flight.fromQuery(), flight.fromCode(), flight.toQuery(), flight.toCode(),
                daysFromToday(flight.departureDaysFromToday()));
    }

    /** Invalid on purpose: departs from and arrives at the same airport. */
    public static FlightTrip sameAirportFlightTrip() {
        FlightTrip trip = flightTrip();
        return new FlightTrip(trip.fromQuery(), trip.fromCode(), trip.fromQuery(), trip.fromCode(), trip.departure());
    }

    /** Text that matches no airport. */
    public static String unknownAirport() {
        return DEFAULTS.flight().unknownAirport();
    }
}
