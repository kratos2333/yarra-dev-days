package dev.yarradevdays.seed;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.HashMap;
import java.util.Map;

import dev.yarradevdays.conference.Conference;
import dev.yarradevdays.conference.ConferenceRepository;
import dev.yarradevdays.schedule.CoSpeaker;
import dev.yarradevdays.schedule.CoSpeakerRepository;
import dev.yarradevdays.schedule.ScheduleBreak;
import dev.yarradevdays.schedule.ScheduleBreakRepository;
import dev.yarradevdays.schedule.Session;
import dev.yarradevdays.schedule.SessionRepository;
import dev.yarradevdays.speaker.Speaker;
import dev.yarradevdays.speaker.SpeakerRepository;
import dev.yarradevdays.submission.Submission;
import dev.yarradevdays.submission.SubmissionRepository;

import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import tools.jackson.databind.json.JsonMapper;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Loads the JSON sample into an empty database. */
@Component
class SampleDataLoader implements CommandLineRunner {

	private static final Logger log = LoggerFactory.getLogger(SampleDataLoader.class);

	private final JsonMapper jsonMapper;

	private final Validator validator;

	private final Resource file;

	private final ConferenceRepository conferences;

	private final SpeakerRepository speakers;

	private final SubmissionRepository submissions;

	private final SessionRepository sessions;

	private final ScheduleBreakRepository breaks;

	private final CoSpeakerRepository coSpeakers;

	SampleDataLoader(JsonMapper jsonMapper, Validator validator,
			@Value("classpath:data/yarra-dev-days-2027.json") Resource file, ConferenceRepository conferences,
			SpeakerRepository speakers, SubmissionRepository submissions, SessionRepository sessions,
			ScheduleBreakRepository breaks, CoSpeakerRepository coSpeakers) {
		this.jsonMapper = jsonMapper;
		this.validator = validator;
		this.file = file;
		this.conferences = conferences;
		this.speakers = speakers;
		this.submissions = submissions;
		this.sessions = sessions;
		this.breaks = breaks;
		this.coSpeakers = coSpeakers;
	}

	@Override
	@Transactional
	public void run(String... args) throws Exception {
		if (conferences.count() > 0) {
			log.info("Sample data already loaded, skipping {}", file.getFilename());
			return;
		}
		load();
	}

	public void load() throws Exception {
		SampleData data = jsonMapper.readValue(file.getInputStream(), SampleData.class);
		var violations = validator.validate(data);
		if (!violations.isEmpty()) {
			throw new ConstraintViolationException(file.getFilename() + " has problems", violations);
		}

		var conferenceJson = data.conference();
		ZoneId zone = ZoneId.of(conferenceJson.timeZone());
		Conference conference = conferences.save(new Conference(null, conferenceJson.name(), conferenceJson.city(),
				conferenceJson.venue(), conferenceJson.timeZone(), conferenceJson.startsOn(), conferenceJson.endsOn(),
				instant(conferenceJson.cfpOpensAt(), zone), instant(conferenceJson.cfpClosesAt(), zone)));

		Map<String, Speaker> byUsername = new HashMap<>();
		for (SampleData.SpeakerJson speakerJson : data.speakers()) {
			byUsername.put(speakerJson.githubUsername(),
					speakers.save(new Speaker(null, speakerJson.name(), speakerJson.email(), speakerJson.jobTitle(),
							speakerJson.company(), speakerJson.bio(), speakerJson.githubUsername(),
							speakerJson.avatarUrl())));
		}

		for (SampleData.TalkJson talk : data.talks()) {
			Speaker speaker = byUsername.get(talk.speaker());
			if (speaker == null) {
				throw new IllegalStateException("Talk \"%s\" names speaker \"%s\", who is not in %s"
					.formatted(talk.title(), talk.speaker(), file.getFilename()));
			}
			Submission submission = submissions.save(new Submission(null, conference.requireId(), speaker.requireId(),
					talk.title(), talk.description(), talk.level(), talk.format(), talk.track(), talk.status(),
					instant(talk.submittedAt(), zone)));
			var additional = talk.coSpeakers();
			if (additional != null) {
				for (String username : additional.stream().distinct().toList()) {
					Speaker coSpeaker = byUsername.get(username);
					if (coSpeaker == null) {
						throw new IllegalStateException("Unknown co-speaker \"" + username + "\" on \"" + talk.title() + "\"");
					}
					if (!coSpeaker.requireId().equals(speaker.requireId())) {
						coSpeakers.save(new CoSpeaker(null, submission.requireId(), coSpeaker.requireId()));
					}
				}
			}
			var slot = talk.session();
			if (slot != null) {
				sessions.save(new Session(null, conference.requireId(), submission.requireId(), slot.room(),
						instant(slot.day(), slot.starts(), zone), instant(slot.day(), slot.ends(), zone)));
			}
		}

		data.breaks().forEach(pause -> breaks.save(new ScheduleBreak(null, conference.requireId(), pause.label(),
				instant(pause.day(), pause.starts(), zone), instant(pause.day(), pause.ends(), zone))));

		log.info("Loaded {} with {} speakers and {} talks from {}", conference.name(), data.speakers().size(),
				data.talks().size(), file.getFilename());
	}

	private static Instant instant(LocalDateTime local, ZoneId zone) {
		return local.atZone(zone).toInstant();
	}

	private static Instant instant(LocalDate day, LocalTime time, ZoneId zone) {
		return instant(day.atTime(time), zone);
	}

}
