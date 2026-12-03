package dev.yarradevdays.seed;

import dev.yarradevdays.TestcontainersConfiguration;
import dev.yarradevdays.speaker.SpeakerRepository;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
class DemoResetTests {

	@Autowired
	DemoReset reset;

	@Autowired
	SpeakerRepository speakers;

	@Test
	void resetRestoresTheSampleCast() throws Exception {
		reset.reset();
		assertThat(speakers.count()).isEqualTo(35);
		assertThat(speakers.findByGithubUsername("harperq")).isPresent();
	}

}
