package dev.yarradevdays.conference;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Objects;

import org.jspecify.annotations.Nullable;

import org.springframework.data.annotation.Id;

public record Conference(
		@Id @Nullable Long id,
		String name,
		String city,
		String venue,
		String timeZone,
		LocalDate startsOn,
		LocalDate endsOn,
		Instant cfpOpensAt,
		Instant cfpClosesAt) {

	public Long requireId() {
		return Objects.requireNonNull(id, "Conference is not saved yet, so it has no id");
	}

	public ZoneId zone() {
		return ZoneId.of(timeZone);
	}

	public Cfp cfp(Instant now) {
		if (now.isBefore(cfpOpensAt)) {
			return Cfp.NOT_OPEN;
		}
		return now.isBefore(cfpClosesAt) ? Cfp.OPEN : Cfp.CLOSED;
	}

}
