package dev.yarradevdays;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import org.jspecify.annotations.Nullable;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * Settings from {@code application.yaml}. {@code @Validated} checks them at startup,
 * so a typo such as {@code max-submissions-per-speaker: 0} stops the app with a clear message.
 */
@Validated
@ConfigurationProperties("yarradev")
public record YarraProperties(@NotNull @Valid Cfp cfp, @NotEmpty List<@Valid Room> rooms, @Nullable LocalDate today) {

	public record Cfp(@Min(1) int maxSubmissionsPerSpeaker, @Min(0) int closingSoonDays) {
	}

	public record Room(@NotBlank String name, @Positive int seats) {

		public String seatsLabel() {
			return String.format(Locale.US, "%,d seats", seats);
		}

	}

}
