package dev.yarradevdays.home;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

import dev.yarradevdays.conference.CfpBadge;
import dev.yarradevdays.conference.Conference;
import dev.yarradevdays.schedule.Lineup.SpeakerCard;
import dev.yarradevdays.submission.Track;

public record LandingPage(Conference conference, CfpBadge cfp, List<SpeakerCard> featured, int speakerCount,
		List<TrackSummary> tracks) {

	public String dates() {
		var from = conference.startsOn();
		var to = conference.endsOn();
		var monthDay = DateTimeFormatter.ofPattern("MMMM d", Locale.US);
		if (from.getMonth() == to.getMonth()) {
			return monthDay.format(from) + "–" + to.getDayOfMonth();
		}
		return monthDay.format(from) + " – " + monthDay.format(to);
	}

	public record TrackSummary(Track track, long sessions) {
	}

}
