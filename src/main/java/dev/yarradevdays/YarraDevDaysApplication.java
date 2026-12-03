package dev.yarradevdays;

import java.time.Clock;
import java.time.Duration;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

import org.jspecify.annotations.Nullable;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.context.annotation.Bean;
import org.springframework.data.jdbc.core.dialect.JdbcDialect;
import org.springframework.data.jdbc.core.dialect.JdbcPostgresDialect;

@SpringBootApplication
@ConfigurationPropertiesScan
public class YarraDevDaysApplication {

	public static void main(String[] args) {
		SpringApplication.run(YarraDevDaysApplication.class, args);
	}

	@Bean
	Clock clock(YarraProperties properties) {
		return demoClock(Clock.systemUTC(), properties.today());
	}

	/**
	 * Clock the app reads. When {@code yarradev.today} is set, the clock shifts by whole
	 * days so the call for papers stays open for the demo. The time of day stays real.
	 * Without the property, this is the system clock.
	 */
	static Clock demoClock(Clock real, @Nullable LocalDate today) {
		if (today == null) {
			return real;
		}
		long days = ChronoUnit.DAYS.between(LocalDate.now(real), today);
		return Clock.offset(real, Duration.ofDays(days));
	}

	@Bean
	JdbcDialect jdbcDialect() {
		// Spring Data AOT needs the dialect at build time, before a connection exists.
		return JdbcPostgresDialect.INSTANCE;
	}

}
