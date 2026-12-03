package dev.yarradevdays.schedule;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import dev.yarradevdays.YarraProperties;
import dev.yarradevdays.YarraProperties.Room;
import dev.yarradevdays.conference.Conference;
import dev.yarradevdays.schedule.ScheduleView.Card;
import dev.yarradevdays.schedule.ScheduleView.Day;
import dev.yarradevdays.schedule.ScheduleView.Pause;
import dev.yarradevdays.schedule.ScheduleView.Plenary;
import dev.yarradevdays.schedule.ScheduleView.Row;
import dev.yarradevdays.schedule.ScheduleView.Slot;
import dev.yarradevdays.submission.Format;
import dev.yarradevdays.submission.Track;

import org.jspecify.annotations.Nullable;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

/** Lays one day out as rows of time slots and room columns. */
@Service
class Schedule {

	private final Program program;

	private final ScheduleBreakRepository breaks;

	private final YarraProperties properties;

	Schedule(Program program, ScheduleBreakRepository breaks, YarraProperties properties) {
		this.program = program;
		this.breaks = breaks;
		this.properties = properties;
	}

	ScheduleView day(Conference conference, @Nullable LocalDate requested, @Nullable Track track,
			@Nullable Format format) {
		ZoneId zone = conference.zone();
		List<ScheduledTalk> talks = program.talks(conference);
		List<Day> days = days(conference, talks);
		LocalDate day = requested != null ? requested : defaultDay(days);
		if (days.stream().noneMatch(candidate -> candidate.date().equals(day))) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, day + " is not a day of " + conference.name());
		}

		List<ScheduledTalk> today = talks.stream()
			.filter(talk -> dayOf(talk.session().startsAt(), zone).equals(day))
			.toList();
		List<Room> rooms = rooms(today);
		List<Format> formats = today.stream()
			.map(talk -> talk.submission().format())
			.filter(kind -> kind != Format.KEYNOTE)
			.distinct()
			.sorted()
			.toList();

		Map<Instant, List<ScheduledTalk>> byStart = new TreeMap<>();
		today.forEach(talk -> byStart.computeIfAbsent(talk.session().startsAt(), ignored -> new ArrayList<>()).add(talk));
		List<Map.Entry<Instant, Row>> rows = new ArrayList<>();
		byStart.forEach((start, group) -> {
			Row row = row(group, rooms, track, format, zone);
			if (row != null) {
				rows.add(Map.entry(start, row));
			}
		});
		breaks.findByConferenceIdOrderByStartsAt(conference.requireId()).stream()
			.filter(pause -> dayOf(pause.startsAt(), zone).equals(day))
			.forEach(pause -> rows.add(Map.entry(pause.startsAt(),
					new Pause(Times.time(pause.startsAt(), zone), Times.time(pause.endsAt(), zone), pause.label()))));
		rows.sort(Map.Entry.comparingByKey());

		String zoneName = Times.ZONE.format(day.atStartOfDay(zone));
		return new ScheduleView(conference.requireId(), days, day, zoneName, track, format, formats, rooms,
				rows.stream().map(Map.Entry::getValue).toList(), today.size());
	}

	private @Nullable Row row(List<ScheduledTalk> group, List<Room> rooms, @Nullable Track track,
			@Nullable Format format, ZoneId zone) {
		ScheduledTalk first = group.getFirst();
		String starts = Times.time(first.session().startsAt(), zone);
		String ends = Times.time(first.session().endsAt(), zone);
		if (first.submission().format() == Format.KEYNOTE) {
			return matches(first, track, format) ? new Plenary(starts, ends, card(first)) : null;
		}
		List<@Nullable Card> cells = new ArrayList<>();
		for (Room room : rooms) {
			cells.add(group.stream()
				.filter(talk -> talk.session().room().equals(room.name()) && matches(talk, track, format))
				.findFirst()
				.map(Schedule::card)
				.orElse(null));
		}
		return cells.stream().allMatch(cell -> cell == null) ? null : new Slot(starts, ends, cells);
	}

	private static boolean matches(ScheduledTalk talk, @Nullable Track track, @Nullable Format format) {
		return (track == null || talk.submission().track() == track)
				&& (format == null || talk.submission().format() == format);
	}

	private static Card card(ScheduledTalk talk) {
		var submission = talk.submission();
		return new Card(submission.requireId(), submission.title(), talk.speakerNames(), submission.track(),
				submission.format(), submission.level(), talk.session().room());
	}

	private List<Room> rooms(List<ScheduledTalk> today) {
		Map<String, Room> rooms = new LinkedHashMap<>();
		properties.rooms().forEach(room -> rooms.put(room.name(), room));
		today.forEach(talk -> rooms.putIfAbsent(talk.session().room(), new Room(talk.session().room(), 0)));
		return List.copyOf(rooms.values());
	}

	private static List<Day> days(Conference conference, List<ScheduledTalk> talks) {
		ZoneId zone = conference.zone();
		List<Day> days = new ArrayList<>();
		int conferenceDay = 0;
		for (LocalDate date = conference.startsOn(); !date.isAfter(conference.endsOn()); date = date.plusDays(1)) {
			LocalDate current = date;
			List<Format> formats = talks.stream()
				.filter(talk -> dayOf(talk.session().startsAt(), zone).equals(current))
				.map(talk -> talk.submission().format())
				.toList();
			boolean workshops = !formats.isEmpty() && formats.stream().allMatch(kind -> kind == Format.WORKSHOP);
			String caption = workshops ? "Workshops" : "Conference day " + (++conferenceDay);
			days.add(new Day(date, Times.DAY.format(date), Times.SHORT_DAY.format(date), caption));
		}
		return days;
	}

	private static LocalDate defaultDay(List<Day> days) {
		return days.stream()
			.filter(day -> !day.caption().equals("Workshops"))
			.findFirst()
			.or(() -> days.stream().findFirst())
			.map(Day::date)
			.orElseThrow();
	}

	private static LocalDate dayOf(Instant instant, ZoneId zone) {
		return instant.atZone(zone).toLocalDate();
	}

}
