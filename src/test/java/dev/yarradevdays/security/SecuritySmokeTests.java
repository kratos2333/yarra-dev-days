package dev.yarradevdays.security;

import dev.yarradevdays.TestcontainersConfiguration;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class SecuritySmokeTests {

	@Autowired
	MockMvcTester mvc;

	@Test
	void homeIsPublicAndOrganizerRoutesAskForALogin() {
		assertThat(mvc.get().uri("/")).hasStatusOk();
		assertThat(mvc.get().uri("/organizer")).hasStatus3xxRedirection().hasRedirectedUrl("/login");
		assertThat(mvc.get().uri("/login")).hasStatusOk().bodyText().contains("nell");
	}

}
