package dev.yarradevdays.api;

import dev.yarradevdays.TestcontainersConfiguration;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.client.RestTestClient;

@SpringBootTest
@AutoConfigureRestTestClient
@Import(TestcontainersConfiguration.class)
class ScheduleClientTests {

	@Autowired
	RestTestClient client;

	@Test
	void aClientCanReadTheSchedule() {
		client.get().uri("/api/schedule").exchange().expectStatus().isOk()
			.expectBody().jsonPath("$.sessions[0].speaker").exists();
	}

}
