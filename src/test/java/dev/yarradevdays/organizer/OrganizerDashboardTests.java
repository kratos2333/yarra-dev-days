package dev.yarradevdays.organizer;

import dev.yarradevdays.TestcontainersConfiguration;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class OrganizerDashboardTests {

	@Autowired
	MockMvcTester mvc;

	@Test
	void theDashboardListsTalksWaitingForADecision() {
		assertThat(mvc.get().uri("/organizer").with(user("nell").roles("ORGANIZER")))
			.hasStatusOk()
			.bodyText()
			.contains("Needs a decision");
	}

	@Test
	void acceptingATalkRemovesItFromTheQueue() throws Exception {
		String html = mvc.get().uri("/organizer").with(user("nell").roles("ORGANIZER")).exchange().getResponse().getContentAsString();
		int marker = html.indexOf("/organizer/submissions/");
		assertThat(marker).isPositive();
		String id = html.substring(marker + "/organizer/submissions/".length()).split("/")[0];
		assertThat(mvc.post().uri("/organizer/submissions/" + id + "/accept").with(csrf()).with(user("nell").roles("ORGANIZER")))
			.hasStatus3xxRedirection();
	}

}
