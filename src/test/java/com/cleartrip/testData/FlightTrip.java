package com.cleartrip.testData;

import java.time.*;

/** A flight search: the text typed for each airport, the airport codes and the departure date. */
public record FlightTrip(String fromQuery, String fromCode, String toQuery, String toCode, LocalDate departure) {}
