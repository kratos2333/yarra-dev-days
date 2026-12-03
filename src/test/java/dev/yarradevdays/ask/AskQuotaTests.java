package dev.yarradevdays.ask;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import org.junit.jupiter.api.Test;

import org.springframework.mock.web.MockHttpSession;

import static org.assertj.core.api.Assertions.assertThat;

class AskQuotaTests {

	@Test
	void theSixthQuestionInAnHourIsRefused() {
		AskQuota quota = new AskQuota(new AskLimits(5, 50), Clock.fixed(Instant.parse("2026-10-01T01:00:00Z"), ZoneOffset.UTC));
		MockHttpSession session = new MockHttpSession();
		for (int i = 0; i < 5; i++) {
			assertThat(quota.take(session)).isEqualTo(AskQuota.Result.OK);
		}
		assertThat(quota.take(session)).isEqualTo(AskQuota.Result.VISITOR_LIMIT);
	}

	@Test
	void theDailyCapCountsAcrossSessions() {
		AskQuota quota = new AskQuota(new AskLimits(5, 2), Clock.fixed(Instant.parse("2026-10-01T01:00:00Z"), ZoneOffset.UTC));
		assertThat(quota.take(new MockHttpSession())).isEqualTo(AskQuota.Result.OK);
		assertThat(quota.take(new MockHttpSession())).isEqualTo(AskQuota.Result.OK);
		assertThat(quota.take(new MockHttpSession())).isEqualTo(AskQuota.Result.DAILY_LIMIT);
	}

}
