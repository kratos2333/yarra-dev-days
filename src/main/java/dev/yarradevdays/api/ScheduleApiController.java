package dev.yarradevdays.api;

import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.List;

import dev.yarradevdays.conference.Conference;
import dev.yarradevdays.conference.Conferences;
import dev.yarradevdays.schedule.Program;
import dev.yarradevdays.submission.Format;
import dev.yarradevdays.submission.Track;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Schedule JSON with one speaker per session. Version 2 arrives with co-speakers. */
@RestController
@RequestMapping("/api")
class ScheduleApiController {

	private final Conferences conferences;

	private final Program program;

	ScheduleApiController(Conferences conferences, Program program) {
		this.conferences = conferences;
		this.program = program;
	}

	@GetMapping("/schedule")
	ScheduleV1 schedule() {
		Conference conference = conferences.current();
		ZoneId zone = conference.zone();
		return new ScheduleV1(conference.name(), program.talks(conference).stream()
			.map(talk -> new ScheduleV1.Session(talk.submission().requireId(), talk.submission().title(),
					talk.submission().track(), talk.submission().format(), talk.session().room(),
					talk.session().startsAt().atZone(zone).toOffsetDateTime(),
					talk.session().endsAt().atZone(zone).toOffsetDateTime(), talk.speaker().name()))
			.toList());
	}

	record ScheduleV1(String conference, List<Session> sessions) {
		record Session(Long id, String title, Track track, Format format, String room, OffsetDateTime startsAt,
				OffsetDateTime endsAt, String speaker) {
		}
	}

}
