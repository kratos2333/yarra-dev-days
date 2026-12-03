package dev.yarradevdays.schedule;

import java.time.LocalDate;
import java.util.List;

import dev.yarradevdays.YarraProperties.Room;
import dev.yarradevdays.submission.Format;
import dev.yarradevdays.submission.Level;
import dev.yarradevdays.submission.Track;

import org.jspecify.annotations.Nullable;

/** One day of the schedule, ready to render. */
public record ScheduleView(
		Long conferenceId,
		List<Day> days,
		LocalDate day,
		String zoneName,
		@Nullable Track track,
		@Nullable Format format,
		List<Format> formats,
		List<Room> rooms,
		List<Row> rows,
		int sessionCount) {

	public boolean hasSessions() {
		return rows.stream().anyMatch(row -> !(row instanceof Pause));
	}

	public String link(LocalDate day, @Nullable Track track, @Nullable Format format) {
		StringBuilder url = new StringBuilder("/schedule?day=").append(day);
		if (track != null) {
			url.append("&track=").append(track.name());
		}
		if (format != null) {
			url.append("&format=").append(format.name());
		}
		return url.toString();
	}

	public record Day(LocalDate date, String label, String shortLabel, String caption) {
	}

	public sealed interface Row permits Slot, Plenary, Pause {

		String startsAt();

		String endsAt();

	}

	public record Slot(String startsAt, String endsAt, List<@Nullable Card> cells) implements Row {
	}

	public record Plenary(String startsAt, String endsAt, Card card) implements Row {
	}

	public record Pause(String startsAt, String endsAt, String label) implements Row {
	}

	public record Card(Long talkId, String title, String speaker, Track track, Format format, Level level, String room) {
	}

}
