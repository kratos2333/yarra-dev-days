package dev.yarradevdays.schedule;

import java.time.ZoneId;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import dev.yarradevdays.conference.Conference;
import dev.yarradevdays.speaker.Speaker;
import dev.yarradevdays.speaker.SpeakerRepository;
import dev.yarradevdays.submission.Format;
import dev.yarradevdays.submission.Submission;
import dev.yarradevdays.submission.Track;

import org.springframework.stereotype.Service;

/** Speakers who appear on the public schedule. */
@Service
public class Lineup {

	private final Program program;

	private final SpeakerRepository speakers;

	Lineup(Program program, SpeakerRepository speakers) {
		this.program = program;
		this.speakers = speakers;
	}

	public List<SpeakerCard> speakers(Conference conference) {
		Map<Long, SpeakerCard> cards = new LinkedHashMap<>();
		program.talks(conference).stream()
			.sorted(Comparator.comparing((ScheduledTalk talk) -> talk.submission().format() != Format.KEYNOTE))
			.forEach(talk -> talk.speakers()
				.forEach(speaker -> cards.putIfAbsent(speaker.requireId(), new SpeakerCard(speaker, talk.submission().track()))));
		return List.copyOf(cards.values());
	}

	public List<SpeakerCard> speakersByName(Conference conference) {
		var cards = speakers(conference).stream()
			.collect(Collectors.toMap(card -> card.speaker().requireId(), card -> card));
		if (cards.isEmpty()) {
			return List.of();
		}
		return speakers.findByIdInOrderByNameAsc(cards.keySet()).stream()
			.map(speaker -> Objects.requireNonNull(cards.get(speaker.requireId())))
			.toList();
	}

	public Optional<SpeakerProfile> speaker(Conference conference, Long speakerId) {
		ZoneId zone = conference.zone();
		List<ScheduledTalk> talks = program.talks(conference).stream()
			.filter(talk -> talk.speakers().stream().anyMatch(speaker -> speaker.requireId().equals(speakerId)))
			.toList();
		if (talks.isEmpty()) {
			return Optional.empty();
		}
		List<Talk> scheduled = talks.stream().map(talk -> {
			var session = talk.session();
			return new Talk(talk.submission(), Times.day(session.startsAt(), zone),
					Times.range(session.startsAt(), session.endsAt(), zone), session.room(),
					session.startsAt().atZone(zone).toLocalDate().toString());
		}).toList();
		Speaker speaker = talks.getFirst().speakers().stream()
			.filter(person -> person.requireId().equals(speakerId))
			.findFirst()
			.orElseThrow();
		return Optional.of(new SpeakerProfile(speaker, conference.name(), scheduled));
	}

	public record SpeakerCard(Speaker speaker, Track track) {
	}

	public record SpeakerProfile(Speaker speaker, String conferenceName, List<Talk> talks) {

		public List<Track> tracks() {
			return talks.stream().map(talk -> talk.submission().track()).distinct().toList();
		}

	}

	public record Talk(Submission submission, String day, String time, String room, String date) {
	}

}
