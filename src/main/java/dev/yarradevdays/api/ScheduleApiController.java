package dev.yarradevdays.api;

import java.util.List;
import java.util.Map;

import dev.yarradevdays.conference.ConferenceRepository;
import dev.yarradevdays.schedule.SessionRepository;
import dev.yarradevdays.speaker.SpeakerRepository;
import dev.yarradevdays.submission.SubmissionRepository;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Schedule rows from Postgres. Sample talks are loaded in the next module. */
@RestController
@RequestMapping("/api")
class ScheduleApiController {

	private final ConferenceRepository conferences;

	private final SessionRepository sessions;

	private final SubmissionRepository submissions;

	private final SpeakerRepository speakers;

	ScheduleApiController(ConferenceRepository conferences, SessionRepository sessions, SubmissionRepository submissions,
			SpeakerRepository speakers) {
		this.conferences = conferences;
		this.sessions = sessions;
		this.submissions = submissions;
		this.speakers = speakers;
	}

	@GetMapping("/schedule")
	Map<String, Object> schedule() {
		String name = conferences.findAll().stream().findFirst().map(conference -> conference.name()).orElse("Yarra Dev Days 2027");
		var rows = sessions.findAll().stream().map(session -> {
			var submission = submissions.findById(session.submissionId()).orElseThrow();
			var speaker = speakers.findById(submission.speakerId()).orElseThrow();
			return Map.of("title", submission.title(), "speaker", speaker.name(), "room", session.room());
		}).toList();
		return Map.of("conference", name, "sessions", rows);
	}

}
