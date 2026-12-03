package dev.yarradevdays.seed;

import java.time.ZoneId;

import dev.yarradevdays.TestcontainersConfiguration;
import dev.yarradevdays.conference.ConferenceRepository;
import dev.yarradevdays.schedule.CoSpeakerRepository;
import dev.yarradevdays.schedule.ScheduleBreakRepository;
import dev.yarradevdays.schedule.SessionRepository;
import dev.yarradevdays.speaker.SpeakerRepository;
import dev.yarradevdays.submission.SubmissionRepository;

import org.junit.jupiter.api.Test;

import tools.jackson.databind.json.JsonMapper;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.core.io.ClassPathResource;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties = "spring.flyway.locations=classpath:db/migration,classpath:db/seed")
@Import(TestcontainersConfiguration.class)
class SqlSeedTests {

	@Autowired
	JsonMapper jsonMapper;

	@Autowired
	ConferenceRepository conferences;

	@Autowired
	SpeakerRepository speakers;

	@Autowired
	SubmissionRepository submissions;

	@Autowired
	SessionRepository sessions;

	@Autowired
	ScheduleBreakRepository breaks;

	@Autowired
	CoSpeakerRepository coSpeakers;

	@Test
	void sqlSeedLoadsTheSameShapeAsTheJsonFile() throws Exception {
		SampleData json = jsonMapper.readValue(new ClassPathResource("data/yarra-dev-days-2027.json").getInputStream(),
				SampleData.class);
		ZoneId zone = ZoneId.of(json.conference().timeZone());
		var conference = conferences.findFirstByOrderByStartsOnDesc().orElseThrow();
		assertThat(conference.name()).isEqualTo(json.conference().name());
		assertThat(conference.city()).isEqualTo("Melbourne");
		assertThat(conference.venue()).isEqualTo("Flinders Wharf Hall");
		assertThat(conference.timeZone()).isEqualTo("Australia/Melbourne");
		assertThat(conference.cfpClosesAt()).isEqualTo(json.conference().cfpClosesAt().atZone(zone).toInstant());
		assertThat(speakers.count()).isEqualTo(json.speakers().size());
		assertThat(submissions.count()).isEqualTo(json.talks().size());
		assertThat(sessions.count()).isEqualTo(json.talks().stream().filter(talk -> talk.session() != null).count());
		assertThat(breaks.count()).isEqualTo(json.breaks().size());
		long coSpeakersInJson = json.talks().stream()
			.mapToLong(talk -> talk.coSpeakers() == null ? 0 : talk.coSpeakers().size())
			.sum();
		assertThat(coSpeakers.count()).isEqualTo(coSpeakersInJson);
	}

}
