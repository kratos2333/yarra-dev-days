package dev.yarradevdays.seed;

import dev.yarradevdays.TestcontainersConfiguration;
import dev.yarradevdays.speaker.SpeakerRepository;
import dev.yarradevdays.submission.Status;
import dev.yarradevdays.submission.SubmissionRepository;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
class SampleDataLoaderTests {

	@Autowired
	SpeakerRepository speakers;

	@Autowired
	SubmissionRepository submissions;

	@Test
	void theSeedHasTheCourseScale() {
		assertThat(speakers.count()).isEqualTo(35);
		assertThat(submissions.count()).isEqualTo(54);
		assertThat(submissions.findAll().stream().filter(talk -> talk.status() == Status.ACCEPTED).count()).isEqualTo(50);
		assertThat(submissions.findAll().stream().filter(talk -> talk.status() == Status.SUBMITTED).count()).isEqualTo(3);
		assertThat(submissions.findAll().stream().filter(talk -> talk.status() == Status.REJECTED).count()).isEqualTo(1);
		assertThat(speakers.findByGithubUsername("harperq")).isPresent();
		assertThat(speakers.findByGithubUsername("mirae")).isPresent();
	}

}
