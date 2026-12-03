package dev.yarradevdays.github;

import org.springframework.resilience.annotation.ConcurrencyLimit;
import org.springframework.resilience.annotation.Retryable;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpServerErrorException;

/**
 * Fetches one profile. A 5xx is tried again up to three times, waiting 100ms,
 * then 200ms, then 400ms. A 404 is not retried. At most 10 calls run at once.
 */
@Component
class GitHubProfiles {

	private final GitHub gitHub;

	GitHubProfiles(GitHub gitHub) {
		this.gitHub = gitHub;
	}

	@ConcurrencyLimit(10)
	@Retryable(includes = HttpServerErrorException.class, maxRetries = 3, delay = 100, multiplier = 2)
	public GitHubUser fetch(String username, SyncStats stats) {
		return stats.call(() -> gitHub.user(username));
	}

}
