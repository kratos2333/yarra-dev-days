package dev.yarradevdays.schedule;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import dev.yarradevdays.conference.Conference;
import dev.yarradevdays.speaker.Speaker;
import dev.yarradevdays.speaker.SpeakerRepository;
import dev.yarradevdays.submission.Submission;
import dev.yarradevdays.submission.SubmissionRepository;

import org.springframework.stereotype.Service;

/** Talks on the schedule, in time order. One speaker each, until co-speakers arrive. */
@Service
public class Program {

	private final SessionRepository sessions;

	private final SubmissionRepository submissions;

	private final SpeakerRepository speakers;

	Program(SessionRepository sessions, SubmissionRepository submissions, SpeakerRepository speakers) {
		this.sessions = sessions;
		this.submissions = submissions;
		this.speakers = speakers;
	}

	public List<ScheduledTalk> talks(Conference conference) {
		List<Session> scheduled = sessions.findByConferenceIdOrderByStartsAt(conference.requireId());
		Map<Long, Submission> byId = byId(submissions.findAllById(scheduled.stream().map(Session::submissionId).toList()),
				Submission::requireId);
		var speakerIds = byId.values().stream().map(Submission::speakerId).distinct().toList();
		Map<Long, Speaker> speakersById = byId(speakers.findAllById(speakerIds), Speaker::requireId);
		return scheduled.stream().map(session -> {
			Submission submission = byId.get(session.submissionId());
			if (submission == null) {
				throw new IllegalStateException("Session points at talk " + session.submissionId() + ", which is missing");
			}
			Speaker speaker = speakersById.get(submission.speakerId());
			if (speaker == null) {
				throw new IllegalStateException("Talk " + submission.id() + " points at a missing speaker");
			}
			return new ScheduledTalk(session, submission, List.of(speaker));
		}).toList();
	}

	private static <T> Map<Long, T> byId(List<T> items, Function<T, Long> id) {
		return items.stream().collect(Collectors.toMap(id, Function.identity()));
	}

}
