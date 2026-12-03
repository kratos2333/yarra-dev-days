package dev.yarradevdays.github;

import java.time.Duration;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

/**
 * Dials for the in-app GitHub stand-in.
 *
 * @param latency how long each request waits, like a network call
 * @param failEvery fail every Nth request with 503, or 0 to never fail
 */
@ConfigurationProperties("yarradev.fake-github")
public record FakeGitHubProperties(@DefaultValue("500ms") Duration latency, @DefaultValue("0") int failEvery) {
}
