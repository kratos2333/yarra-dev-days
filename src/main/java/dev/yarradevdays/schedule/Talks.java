package dev.yarradevdays.schedule;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

import java.util.Locale;
import java.util.Map;
import dev.yarradevdays.conference.Conference;
import dev.yarradevdays.speaker.Speaker;
import dev.yarradevdays.submission.Submission;
import dev.yarradevdays.submission.Track;

import org.jspecify.annotations.Nullable;

import org.springframework.stereotype.Service;

@Service
public class Talks {

	private static final DateTimeFormatter ISO = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mmXXX");

	private final Program program;

	Talks(Program program) {
		this.program = program;
	}

	Optional<TalkDetail> talk(Conference conference, Long id) {
		ZoneId zone = conference.zone();
		List<ScheduledTalk> talks = program.talks(conference);
		return talks.stream().filter(talk -> talk.submission().requireId().equals(id)).findFirst().map(talk -> {
			var session = talk.session();
			List<AlsoNow> alsoNow = talks.stream()
				.filter(other -> other != talk && other.session().startsAt().equals(session.startsAt()))
				.map(other -> new AlsoNow(other.submission().requireId(), other.submission().title(),
						other.speakerNames(), other.submission().track(), other.session().room()))
				.toList();
			return new TalkDetail(conference.requireId(), talk.submission(), talk.speakers(),
					Times.day(session.startsAt(), zone), Times.range(session.startsAt(), session.endsAt(), zone),
					session.startsAt().atZone(zone).toLocalDate().toString(), ISO.format(session.startsAt().atZone(zone)),
					session.room(), seats(session.room()), alsoNow);
		});
	}

	private static final Map<String, Integer> SEATS = Map.of("Wharf Hall", 1200, "Lantern", 400, "Tramway", 250);

	private @Nullable String seats(String room) {
		Integer seats = SEATS.get(room);
		return seats == null ? null : String.format(Locale.US, "%,d seats", seats);
	}

	public record TalkDetail(Long conferenceId, Submission submission, List<Speaker> speakers, String day, String time,
			String date, String startsAt, String room, @Nullable String seats, List<AlsoNow> alsoNow) {
	}

	public record AlsoNow(Long id, String title, String speaker, Track track, String room) {
	}

}
