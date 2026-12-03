package dev.yarradevdays.ask;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;

import dev.yarradevdays.YarraProperties;
import dev.yarradevdays.conference.Conference;
import dev.yarradevdays.conference.Conferences;
import dev.yarradevdays.schedule.Lineup;
import dev.yarradevdays.schedule.Program;
import dev.yarradevdays.schedule.ScheduleBreakRepository;
import dev.yarradevdays.schedule.ScheduledTalk;
import dev.yarradevdays.speaker.Speaker;

import org.jspecify.annotations.Nullable;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

/** Tools Ask the Desk can call. The model sees these return values, not the database. */
@Component
class ConferenceGuide {

	private static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy", Locale.US);

	private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("h:mm a", Locale.US);

	private final Conferences conferences;

	private final Program program;

	private final Lineup lineup;

	private final ScheduleBreakRepository breaks;

	private final YarraProperties properties;

	private final Clock clock;

	ConferenceGuide(Conferences conferences, Program program, Lineup lineup, ScheduleBreakRepository breaks,
			YarraProperties properties, Clock clock) {
		this.conferences = conferences;
		this.program = program;
		this.lineup = lineup;
		this.breaks = breaks;
		this.properties = properties;
		this.clock = clock;
	}

	@Tool(description = "Facts about Yarra Dev Days: dates, city, venue, time zone, rooms, tickets, and the call for papers")
	ConferenceFacts conference() {
		Conference conference = conferences.current();
		ZoneId zone = conference.zone();
		Instant now = clock.instant();
		return new ConferenceFacts(conference.name(), conference.city(), conference.venue(), conference.timeZone(),
				DAY.format(conference.startsOn()), DAY.format(conference.endsOn()),
				"The first day is full-day workshops. Talks run on the other days.",
				properties.rooms().stream().map(room -> room.name() + " (" + room.seatsLabel() + ")").toList(),
				dateTime(conference.cfpOpensAt(), zone), dateTime(conference.cfpClosesAt(), zone),
				conference.cfp(now).name(), properties.cfp().maxSubmissionsPerSpeaker(),
				"Yarra Dev Days is a fictional conference used to teach Spring Boot 4. There are no real tickets.",
				DAY.format(now.atZone(zone)));
	}

	@Tool(description = "Every session and break on one day, in order. Pass a date as yyyy-MM-dd.")
	DaySchedule schedule(@ToolParam(description = "The day as yyyy-MM-dd, for example 2027-11-17") String date) {
		Conference conference = conferences.current();
		ZoneId zone = conference.zone();
		LocalDate day;
		try {
			day = LocalDate.parse(date);
		}
		catch (DateTimeParseException ex) {
			return new DaySchedule(date, "Use a date like 2027-11-17.", List.of(), List.of());
		}
		if (day.isBefore(conference.startsOn()) || day.isAfter(conference.endsOn())) {
			return new DaySchedule(date, "That is not a day of " + conference.name() + ".", List.of(), List.of());
		}
		List<SessionBrief> sessions = program.talks(conference).stream()
			.filter(talk -> talk.session().startsAt().atZone(zone).toLocalDate().equals(day))
			.map(talk -> brief(talk, zone))
			.toList();
		List<String> pauses = breaks.findByConferenceIdOrderByStartsAt(conference.requireId()).stream()
			.filter(pause -> pause.startsAt().atZone(zone).toLocalDate().equals(day))
			.map(pause -> time(pause.startsAt(), zone) + " to " + time(pause.endsAt(), zone) + ": " + pause.label())
			.toList();
		return new DaySchedule(DAY.format(day), null, sessions, pauses);
	}

	@Tool(description = "Find sessions by words in the title, description, track, format, level, or speaker names")
	List<SessionBrief> findSessions(@ToolParam(description = "A topic, for example virtual threads") String query) {
		Conference conference = conferences.current();
		List<String> words = words(query);
		return program.talks(conference).stream()
			.filter(talk -> matches(words, talk.submission().title(), talk.submission().description(),
					talk.submission().track().label(), talk.submission().format().label(),
					talk.submission().level().label(), talk.speakerNames()))
			.map(talk -> brief(talk, conference.zone()))
			.toList();
	}

	@Tool(description = "Find speakers by name, company, or GitHub username, with their sessions")
	List<SpeakerInfo> findSpeakers(@ToolParam(description = "A name or part of one") String name) {
		Conference conference = conferences.current();
		List<String> words = words(name);
		return lineup.speakers(conference).stream()
			.map(Lineup.SpeakerCard::speaker)
			.filter(speaker -> matches(words, speaker.name(), speaker.company(), speaker.githubUsername()))
			.flatMap(speaker -> lineup.speaker(conference, speaker.requireId()).stream())
			.map(profile -> {
				Speaker speaker = profile.speaker();
				return new SpeakerInfo(speaker.name(), speaker.headline(), speaker.bio(),
						"/speakers/" + speaker.requireId(),
						profile.talks().stream()
							.map(talk -> talk.submission().title() + ", " + talk.day() + ", " + talk.time() + ", "
									+ talk.room() + " (/talks/" + talk.submission().requireId() + ")")
							.toList());
			})
			.toList();
	}

	private static SessionBrief brief(ScheduledTalk talk, ZoneId zone) {
		var submission = talk.submission();
		return new SessionBrief(submission.title(), talk.speakerNames(), DAY.format(talk.session().startsAt().atZone(zone)),
				time(talk.session().startsAt(), zone) + " to " + time(talk.session().endsAt(), zone),
				talk.session().room(), submission.track().label(), submission.format().label(),
				submission.level().label(), submission.description(), "/talks/" + submission.requireId());
	}

	private static String dateTime(Instant instant, ZoneId zone) {
		return DAY.format(instant.atZone(zone)) + " " + time(instant, zone);
	}

	private static String time(Instant instant, ZoneId zone) {
		return TIME.format(instant.atZone(zone));
	}

	private static List<String> words(String text) {
		return Arrays.stream(text.toLowerCase(Locale.US).split("\\W+")).filter(word -> !word.isBlank()).toList();
	}

	private static boolean matches(List<String> words, @Nullable String... fields) {
		String haystack = String.join(" ", Stream.of(fields).map(field -> field == null ? "" : field.toLowerCase(Locale.US)).toList());
		return !words.isEmpty() && words.stream().allMatch(haystack::contains);
	}

	record ConferenceFacts(String name, String city, String venue, String timeZone, String startsOn, String endsOn,
			String shape, List<String> rooms, String cfpOpensAt, String cfpClosesAt, String cfpStatus,
			int maxSubmissionsPerSpeaker, String tickets, String today) {
	}

	record DaySchedule(String day, @Nullable String note, List<SessionBrief> sessions, List<String> breaks) {
	}

	record SessionBrief(String title, String speakers, String day, String time, String room, String track, String format,
			String level, String description, String path) {
	}

	record SpeakerInfo(String name, String headline, @Nullable String bio, String path, List<String> sessions) {
	}

}
