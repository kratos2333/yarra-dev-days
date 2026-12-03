package dev.yarradevdays.schedule;

import java.util.Locale;

/** A room on the schedule. Module 10 moves this into configuration properties. */
public record Room(String name, int seats) {

	public String seatsLabel() {
		return String.format(Locale.US, "%,d seats", seats);
	}

}
