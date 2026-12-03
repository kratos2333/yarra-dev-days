package dev.yarradevdays.github;

import java.time.Duration;

import dev.yarradevdays.TestcontainersConfiguration;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.context.annotation.Import;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = WebEnvironment.DEFINED_PORT, properties = "server.port=18181")
@Import(TestcontainersConfiguration.class)
class GitHubSyncTests {

	@Autowired
	GitHubSync sync;

	@Autowired
	FakeGitHubController fakeGitHub;

	@Test
	void aQuietFakeGitHubRefreshesEverySpeaker() {
		fakeGitHub.tune(Duration.ZERO, 0);
		SyncResult result = sync.refresh(SyncResult.Mode.ONE_AT_A_TIME);
		assertThat(result.speakers()).isEqualTo(35);
		assertThat(result.failed()).isZero();
		assertThat(result.retried()).isZero();
	}

	@Test
	void virtualThreadsStayInsideTheConcurrencyLimit() {
		fakeGitHub.tune(Duration.ofMillis(20), 0);
		SyncResult result = sync.refresh(SyncResult.Mode.VIRTUAL_THREADS);
		assertThat(result.failed()).isZero();
		assertThat(result.peak()).isBetween(1, 10);
	}

}
