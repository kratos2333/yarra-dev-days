package dev.yarradevdays.api;

import dev.yarradevdays.TestcontainersConfiguration;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class ProblemDetailsTests {

	@Autowired
	MockMvcTester mvc;

	@Test
	void anUnacceptableAcceptHeaderIsProblemDetails() {
		assertThat(mvc.get().uri("/api/schedule").accept(MediaType.APPLICATION_XML))
			.hasStatus(406)
			.hasContentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON);
	}

}
