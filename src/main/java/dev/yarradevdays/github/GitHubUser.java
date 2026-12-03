package dev.yarradevdays.github;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import org.jspecify.annotations.Nullable;

/** Fields we read from a GitHub user. Extra JSON properties are ignored. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record GitHubUser(String login, @Nullable String name, @Nullable String company, @Nullable String bio,
		@JsonProperty("avatar_url") @Nullable String avatarUrl) {
}
