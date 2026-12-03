package dev.yarradevdays.github;

import java.io.IOException;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Function;
import java.util.stream.Collectors;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import org.jspecify.annotations.Nullable;

import tools.jackson.databind.json.JsonMapper;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

/**
 * Stands in for api.github.com. The speakers are fictional, so the demo never
 * calls the real API. Answers slowly, and fails every Nth request with 503.
 */
@RestController
@RequestMapping("/fake-github")
class FakeGitHubController {

	private final Map<String, GitHubUser> users;

	private volatile Duration latency;

	private volatile int failEvery;

	private final AtomicLong requests = new AtomicLong();

	FakeGitHubController(JsonMapper jsonMapper, @Value("classpath:data/yarra-dev-days-2027.json") Resource seed,
			FakeGitHubProperties properties) throws IOException {
		this.users = jsonMapper.readValue(seed.getInputStream(), Seed.class).speakers().stream()
			.map(speaker -> new GitHubUser(speaker.githubUsername(), speaker.name(), speaker.company(), speaker.bio(),
					speaker.avatarUrl()))
			.collect(Collectors.toMap(GitHubUser::login, Function.identity()));
		this.latency = properties.latency();
		this.failEvery = properties.failEvery();
	}

	@GetMapping("/users/{username}")
	GitHubUser user(@PathVariable String username) throws InterruptedException {
		Thread.sleep(latency);
		long n = requests.incrementAndGet();
		if (failEvery > 0 && n % failEvery == 0) {
			throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Fake GitHub is having a moment");
		}
		GitHubUser user = users.get(username);
		if (user == null) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No GitHub user " + username);
		}
		return user;
	}

	void tune(Duration latency, int failEvery) {
		this.latency = latency;
		this.failEvery = failEvery;
		requests.set(0);
	}

	@JsonIgnoreProperties(ignoreUnknown = true)
	record Seed(List<SeedSpeaker> speakers) {
	}

	@JsonIgnoreProperties(ignoreUnknown = true)
	record SeedSpeaker(String name, String githubUsername, @Nullable String company, @Nullable String bio,
			@Nullable String avatarUrl) {
	}

}
