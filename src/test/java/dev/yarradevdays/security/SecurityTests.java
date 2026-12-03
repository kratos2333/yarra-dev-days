package dev.yarradevdays.security;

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
class SecurityTests {

	@Autowired
	MockMvcTester mvc;

	@Test
	void theHomePageIsPublic() {
		assertThat(mvc.get().uri("/")).hasStatusOk().bodyText().contains("Yarra Dev Days");
	}

	@Test
	void aVisitorIsSentToTheLoginPage() {
		assertThat(mvc.get().uri("/cfp")).hasStatus3xxRedirection().hasRedirectedUrl("/login");
	}

	@Test
	void aSpeakerCanOpenTheCallForPapers() {
		assertThat(mvc.get().uri("/cfp").with(user("harperq").roles("SPEAKER"))).hasStatusOk().bodyText().contains("Submit a talk");
	}

	@Test
	void anAttendeeCannotSubmitATalk() {
		assertThat(mvc.get().uri("/cfp").with(user("samira").roles("ATTENDEE"))).hasStatus(403);
	}

	@Test
	void anAttendeeCanOpenTickets() {
		assertThat(mvc.get().uri("/tickets").with(user("samira").roles("ATTENDEE"))).hasStatusOk().bodyText().contains("no checkout");
	}

	@Test
	void anOrganizerCanOpenTheDashboardTheCfpAndTickets() {
		assertThat(mvc.get().uri("/organizer").with(user("nell").roles("ORGANIZER"))).hasStatusOk();
		assertThat(mvc.get().uri("/cfp").with(user("nell").roles("ORGANIZER"))).hasStatusOk();
		assertThat(mvc.get().uri("/tickets").with(user("nell").roles("ORGANIZER"))).hasStatusOk();
	}

	@Test
	void loginFailureStaysOnTheForm() {
		assertThat(mvc.post().uri("/login").with(csrf()).param("username", "nell").param("password", "nope"))
			.hasStatus3xxRedirection();
	}

}
