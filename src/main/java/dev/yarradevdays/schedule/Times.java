package dev.yarradevdays.schedule;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Date and time labels in the conference time zone. */
final class Times {

	static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("EEE, MMMM d", Locale.US);

	static final DateTimeFormatter SHORT_DAY = DateTimeFormatter.ofPattern("EEE d", Locale.US);

	static final DateTimeFormatter ZONE = DateTimeFormatter.ofPattern("zzz", Locale.US);

	private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("h:mm a", Locale.US);

	private Times() {
	}

	static String day(Instant instant, ZoneId zone) {
		return DAY.format(instant.atZone(zone));
	}

	static String time(Instant instant, ZoneId zone) {
		return TIME.format(instant.atZone(zone));
	}

	static String range(Instant starts, Instant ends, ZoneId zone) {
		return time(starts, zone) + " to " + time(ends, zone);
	}

}
