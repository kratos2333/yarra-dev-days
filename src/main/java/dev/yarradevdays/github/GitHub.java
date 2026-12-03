package dev.yarradevdays.github;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;

/**
 * The slice of the GitHub API this app calls. Spring implements the interface.
 * Base URL and headers live under {@code spring.http.serviceclient.github}.
 */
@HttpExchange(accept = "application/vnd.github+json")
public interface GitHub {

	@GetExchange("/users/{username}")
	GitHubUser user(@PathVariable String username);

}
