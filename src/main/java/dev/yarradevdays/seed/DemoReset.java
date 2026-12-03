package dev.yarradevdays.seed;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Restores the sample data on a schedule. Off unless {@code yarradev.demo.reset-cron}
 * is set. The prod profile sets it to 4:00 AM Australia/Melbourne.
 */
@Component
class DemoReset {

	private static final Logger log = LoggerFactory.getLogger(DemoReset.class);

	private final JdbcClient jdbc;

	private final SampleDataLoader loader;

	DemoReset(JdbcClient jdbc, SampleDataLoader loader) {
		this.jdbc = jdbc;
		this.loader = loader;
	}

	@Scheduled(cron = "${yarradev.demo.reset-cron:-}", zone = "Australia/Melbourne")
	@Transactional
	public void reset() throws Exception {
		jdbc.sql("""
				truncate table co_speaker, session, schedule_break, submission, speaker, conference
				restart identity cascade
				""").update();
		loader.load();
		log.info("Demo data restored from the JSON seed");
	}

}
