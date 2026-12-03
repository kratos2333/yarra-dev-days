package dev.yarradevdays.submission;

import org.springframework.stereotype.Component;

/** Counts submissions. Micrometer gauges arrive with OpenTelemetry. */
@Component
class SubmissionMetrics {

	void submitted(Submission submission) {
	}

}
