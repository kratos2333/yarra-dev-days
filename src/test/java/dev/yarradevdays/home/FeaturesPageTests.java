package dev.yarradevdays.home;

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
class FeaturesPageTests {

	@Autowired
	MockMvcTester mvc;

	@Test
	void theFeaturesPageNamesTheBoot4Pieces() {
		assertThat(mvc.get().uri("/features")).hasStatusOk().bodyText()
			.contains("Modular starters")
			.contains("Jackson 3")
			.contains("Virtual threads")
			.contains("API versions")
			.contains("Ask the Desk");
	}

}
