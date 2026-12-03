package dev.yarradevdays.ask;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;

import jakarta.servlet.http.HttpSession;

import org.jspecify.annotations.Nullable;

import org.springframework.stereotype.Component;

/** In-memory quotas: 5 questions per visitor per hour, and a site-wide daily cap. */
@Component
class AskQuota {

	private static final String WINDOW = AskQuota.class.getName() + ".window";

	private static final Duration HOUR = Duration.ofHours(1);

	private final AskLimits limits;

	private final Clock clock;

	private @Nullable LocalDate day;

	private int askedToday;

	AskQuota(AskLimits limits, Clock clock) {
		this.limits = limits;
		this.clock = clock;
	}

	synchronized Result take(HttpSession session) {
		Instant now = clock.instant();
		Window window = session.getAttribute(WINDOW) instanceof Window existing && now.isBefore(existing.start().plus(HOUR))
				? existing : new Window(now, 0);
		if (window.count() >= limits.perVisitorPerHour()) {
			return Result.VISITOR_LIMIT;
		}
		LocalDate today = LocalDate.now(clock);
		if (!today.equals(day)) {
			day = today;
			askedToday = 0;
		}
		if (askedToday >= limits.perDay()) {
			return Result.DAILY_LIMIT;
		}
		askedToday++;
		session.setAttribute(WINDOW, new Window(window.start(), window.count() + 1));
		return Result.OK;
	}

	enum Result {

		OK, VISITOR_LIMIT, DAILY_LIMIT

	}

	record Window(Instant start, int count) implements java.io.Serializable {
	}

}
