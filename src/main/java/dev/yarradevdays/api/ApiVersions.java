package dev.yarradevdays.api;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Retirement dates for version 1 of the schedule API. */
final class ApiVersions {

	private static final ZoneId MELBOURNE = ZoneId.of("Australia/Melbourne");

	static final ZonedDateTime V1_DEPRECATED = LocalDate.of(2026, 8, 12).atStartOfDay(MELBOURNE);

	/** Announced sunset. The header does not turn version 1 off. */
	static final ZonedDateTime V1_SUNSET = LocalDate.of(2027, 1, 31).atStartOfDay(MELBOURNE);

	private ApiVersions() {
	}

	static String sunsetDay() {
		return DateTimeFormatter.ofPattern("MMMM d, yyyy", Locale.US).format(V1_SUNSET);
	}

}
