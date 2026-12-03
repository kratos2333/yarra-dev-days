package dev.yarradevdays;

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
class YarraDevDaysApplicationTests {

	@Autowired
	MockMvcTester mvc;

	@Test
	void emptyDatabaseStillServesTheSchedule() {
		assertThat(mvc.get().uri("/api/schedule")).hasStatusOk().bodyJson().hasPath("$.sessions");
	}

}
