package dev.yarradevdays.speaker;

import java.util.Objects;

import org.jspecify.annotations.Nullable;

import org.springframework.data.annotation.Id;

public record Speaker(
		@Id @Nullable Long id,
		String name,
		String email,
		@Nullable String jobTitle,
		@Nullable String company,
		@Nullable String bio,
		@Nullable String githubUsername,
		@Nullable String avatarUrl) {

	public Long requireId() {
		return Objects.requireNonNull(id, "Speaker is not saved yet, so it has no id");
	}

	public String headline() {
		if (company == null || company.isBlank()) {
			return jobTitle == null ? "" : jobTitle;
		}
		return jobTitle == null ? company : jobTitle + ", " + company;
	}

	/** First letters of the first and last name. "Harper Quinn" is "HQ". */
	public String initials() {
		String[] parts = name.strip().split("\\s+");
		String first = parts[0].substring(0, 1);
		return parts.length == 1 ? first : first + parts[parts.length - 1].substring(0, 1);
	}

}
