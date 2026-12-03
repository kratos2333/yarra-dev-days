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
class MobileAppClientTests {

	@Autowired
	RestTestClient client;

	@Test
	void oldAppStillWorksAndLearnsVersion1IsGoingAway() {
		client.get().uri("/api/schedule")
			.exchange()
			.expectStatus().isOk()
			.expectHeader().valueEquals("Sunset", "Sat, 30 Jan 2027 13:00:00 GMT")
			.expectBody().jsonPath("$.sessions[0].speaker").exists();
	}

	@Test
	void versionTwoListsSpeakers() {
		client.get().uri("/api/v2/schedule")
			.exchange()
			.expectStatus().isOk()
			.expectBody().jsonPath("$.sessions[0].speakers[0].name").exists();
	}

}
