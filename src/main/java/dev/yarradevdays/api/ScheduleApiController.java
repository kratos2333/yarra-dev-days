package dev.yarradevdays.api;

import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.List;

import dev.yarradevdays.conference.Conference;
import dev.yarradevdays.conference.Conferences;
import dev.yarradevdays.schedule.Program;
import dev.yarradevdays.schedule.ScheduledTalk;
import dev.yarradevdays.submission.Format;
import dev.yarradevdays.submission.Track;

import org.jspecify.annotations.Nullable;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * JSON schedule for the mobile app. Version 1 has one speaker per session.
 * Version 2 lists every speaker, including co-speakers, so a shared keynote
 * does not have to drop a name.
 */
@RestController
@RequestMapping("/api")
class ScheduleApiController {

	private final Conferences conferences;

	private final Program program;

	ScheduleApiController(Conferences conferences, Program program) {
		this.conferences = conferences;
		this.program = program;
	}

	@GetMapping(path = { "/schedule", "/{version}/schedule" }, version = "1")
	ScheduleV1 scheduleV1() {
		Conference conference = conferences.current();
		ZoneId zone = conference.zone();
		return new ScheduleV1(conference.name(), program.talks(conference).stream()
			.map(talk -> new ScheduleV1.Session(talk.submission().requireId(), talk.submission().title(),
					talk.submission().track(), talk.submission().format(), talk.session().room(),
					talk.session().startsAt().atZone(zone).toOffsetDateTime(),
					talk.session().endsAt().atZone(zone).toOffsetDateTime(), talk.speaker().name()))
			.toList());
	}

	@GetMapping(path = { "/schedule", "/{version}/schedule" }, version = "2")
	ScheduleV2 scheduleV2() {
		Conference conference = conferences.current();
		ZoneId zone = conference.zone();
		return new ScheduleV2(conference.name(), program.talks(conference).stream()
			.map(talk -> new ScheduleV2.Session(talk.submission().requireId(), talk.submission().title(),
					talk.submission().track(), talk.submission().format(), talk.session().room(),
					talk.session().startsAt().atZone(zone).toOffsetDateTime(),
					talk.session().endsAt().atZone(zone).toOffsetDateTime(), speakers(talk)))
			.toList());
	}

	private static List<ScheduleV2.Speaker> speakers(ScheduledTalk talk) {
		return talk.speakers().stream().map(speaker -> new ScheduleV2.Speaker(speaker.name(), speaker.githubUsername())).toList();
	}

	record ScheduleV1(String conference, List<Session> sessions) {

		record Session(Long id, String title, Track track, Format format, String room, OffsetDateTime startsAt,
				OffsetDateTime endsAt, String speaker) {
		}

	}

	record ScheduleV2(String conference, List<Session> sessions) {

		record Session(Long id, String title, Track track, Format format, String room, OffsetDateTime startsAt,
				OffsetDateTime endsAt, List<Speaker> speakers) {
		}

		record Speaker(String name, @Nullable String github) {
		}

	}

}
