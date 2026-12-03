package dev.yarradevdays;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class DemoClockTests {

	@Test
	void withoutADemoDateTheClockIsUnchanged() {
		Clock real = Clock.fixed(Instant.parse("2027-12-01T01:00:00Z"), ZoneOffset.UTC);
		assertThat(YarraDevDaysApplication.demoClock(real, null)).isSameAs(real);
	}

	@Test
	void aDemoDateShiftsWholeDaysAndKeepsTheTime() {
		Clock real = Clock.fixed(Instant.parse("2027-12-01T01:15:00Z"), ZoneOffset.UTC);
		Clock demo = YarraDevDaysApplication.demoClock(real, LocalDate.of(2026, 10, 1));
		assertThat(LocalDate.now(demo)).isEqualTo(LocalDate.of(2026, 10, 1));
		assertThat(demo.instant().atZone(ZoneOffset.UTC).toLocalTime())
			.isEqualTo(real.instant().atZone(ZoneOffset.UTC).toLocalTime());
	}

}
