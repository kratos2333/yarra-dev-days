package dev.yarradevdays.submission;

import java.time.Instant;
import java.util.Objects;

import org.jspecify.annotations.Nullable;

import org.springframework.data.annotation.Id;

public record Submission(
		@Id @Nullable Long id,
		Long conferenceId,
		Long speakerId,
		String title,
		String description,
		Level level,
		Format format,
		Track track,
		Status status,
		Instant submittedAt) {

	public Submission decide(Status decision) {
		if (status != Status.SUBMITTED) {
			throw new IllegalStateException("\"" + title + "\" already has a decision: " + status);
		}
		if (decision != Status.ACCEPTED && decision != Status.REJECTED) {
			throw new IllegalArgumentException("A decision is ACCEPTED or REJECTED, not " + decision);
		}
		return new Submission(id, conferenceId, speakerId, title, description, level, format, track, decision,
				submittedAt);
	}

	public Long requireId() {
		return Objects.requireNonNull(id, "Submission is not saved yet, so it has no id");
	}

}
