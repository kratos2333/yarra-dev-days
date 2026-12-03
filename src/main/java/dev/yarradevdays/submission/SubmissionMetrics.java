package dev.yarradevdays.submission;

import java.util.Locale;

import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;

import dev.yarradevdays.conference.Conferences;

import org.springframework.stereotype.Component;

/**
 * Call-for-papers gauges and counters. Micrometer exports them over OTLP.
 * Grafana shows {@code yarradev_submissions_pending} and {@code yarradev_submissions_total}.
 */
@Component
class SubmissionMetrics {

	private final MeterRegistry registry;

	SubmissionMetrics(MeterRegistry registry, Conferences conferences, SubmissionRepository submissions) {
		this.registry = registry;
		Gauge.builder("yarradev.submissions.pending",
				() -> submissions.countByConferenceIdAndStatus(conferences.current().requireId(), Status.SUBMITTED))
			.description("Talks that still need a decision")
			.register(registry);
	}

	void submitted(Submission submission) {
		registry.counter("yarradev.submissions", "track", tag(submission.track()), "format", tag(submission.format()))
			.increment();
	}

	private static String tag(Enum<?> value) {
		return value.name().toLowerCase(Locale.US);
	}

}
