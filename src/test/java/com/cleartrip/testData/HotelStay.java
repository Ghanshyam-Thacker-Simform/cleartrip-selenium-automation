package com.cleartrip.testData;

import java.time.*;

/** A hotel search: where, when and for how many people. */
public record HotelStay(String locationQuery, String city, LocalDate checkIn, LocalDate checkOut, int rooms, int adults) {

    /** Option in the search form, e.g. "2 Rooms, 4 Adults". */
    public String guestsOption() {
        return rooms + (rooms == 1 ? " Room, " : " Rooms, ") + adults + (adults == 1 ? " Adult" : " Adults");
    }

    /** Text in the header after searching, e.g. "2 rooms, 4 guests". */
    public String guestsInHeader() {
        return rooms + (rooms == 1 ? " room, " : " rooms, ") + adults + (adults == 1 ? " guest" : " guests");
    }
}
