package dev.yarradevdays.seed;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import dev.yarradevdays.submission.Format;
import dev.yarradevdays.submission.Level;
import dev.yarradevdays.submission.Status;
import dev.yarradevdays.submission.Track;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import org.jspecify.annotations.Nullable;

/**
 * Shape of {@code data/yarra-dev-days-2027.json}. Jackson 3 maps the file onto
 * these records, including dates and enums, with the auto-configured {@code JsonMapper}.
 */
record SampleData(@NotNull @Valid ConferenceJson conference, @NotEmpty List<@Valid SpeakerJson> speakers,
		@NotEmpty List<@Valid TalkJson> talks, List<@Valid BreakJson> breaks) {

	record ConferenceJson(@NotBlank String name, @NotBlank String city, @NotBlank String venue,
			@NotBlank String timeZone, @NotNull LocalDate startsOn, @NotNull LocalDate endsOn,
			@NotNull LocalDateTime cfpOpensAt, @NotNull LocalDateTime cfpClosesAt) {
	}

	record SpeakerJson(@NotBlank String name, @NotBlank @Email String email, @Nullable String jobTitle,
			@Nullable String company, @Nullable String bio, @NotBlank String githubUsername,
			@Nullable String avatarUrl) {
	}

	record TalkJson(@NotBlank String speaker, @NotBlank String title, @NotBlank String description,
			@NotNull Level level, @NotNull Format format, @NotNull Track track, @NotNull Status status,
			@NotNull LocalDateTime submittedAt, @Nullable @Valid SlotJson session,
			@Nullable List<@NotBlank String> coSpeakers) {
	}

	record BreakJson(@NotBlank String label, @NotNull LocalDate day, @NotNull LocalTime starts, @NotNull LocalTime ends) {
	}

	record SlotJson(@NotBlank String room, @NotNull LocalDate day, @NotNull LocalTime starts, @NotNull LocalTime ends) {
	}

}
