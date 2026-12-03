package dev.yarradevdays.schedule;

import java.util.List;
import java.util.stream.Collectors;

import dev.yarradevdays.speaker.Speaker;
import dev.yarradevdays.submission.Submission;

/** A session, its talk, and every presenter, owner first. */
public record ScheduledTalk(Session session, Submission submission, List<Speaker> speakers) {

	public ScheduledTalk {
		speakers = List.copyOf(speakers);
		if (speakers.isEmpty()) {
			throw new IllegalArgumentException("A scheduled talk needs a speaker");
		}
	}

	public Speaker speaker() {
		return speakers.getFirst();
	}

	public String speakerNames() {
		return speakers.stream().map(Speaker::name).collect(Collectors.joining(" & "));
	}

}
