package dev.yarradevdays.api;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@AutoConfigureMockMvc
class SchedulePreviewTests {

	@Autowired
	MockMvcTester mvc;

	@Test
	void scheduleIsHardCoded() {
		assertThat(mvc.get().uri("/api/schedule")).hasStatusOk()
			.bodyJson()
			.extractingPath("$.sessions[0].speaker")
			.isEqualTo("Harper Quinn");
	}

}
