package dev.yarradevdays.home;

import java.time.Clock;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

import dev.yarradevdays.YarraProperties;
import dev.yarradevdays.conference.CfpBadge;
import dev.yarradevdays.conference.Conference;
import dev.yarradevdays.conference.Conferences;
import dev.yarradevdays.schedule.Lineup;
import dev.yarradevdays.schedule.Program;
import dev.yarradevdays.schedule.ScheduledTalk;
import dev.yarradevdays.submission.Track;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
class LandingController {

	private static final int FEATURED = 12;

	private static final List<String> FEATURED_SPEAKERS = List.of("mirae", "harperq", "sorenblake", "amirasolano",
			"theomarch", "niaokonkwo", "julesperrin", "keikowatanabe", "rowanhale", "leilafarouk", "owenbriggs",
			"chiarabenedetti");

	private final Conferences conferences;

	private final Program program;

	private final Lineup lineup;

	private final YarraProperties properties;

	private final Clock clock;

	LandingController(Conferences conferences, Program program, Lineup lineup, YarraProperties properties, Clock clock) {
		this.conferences = conferences;
		this.program = program;
		this.lineup = lineup;
		this.properties = properties;
		this.clock = clock;
	}

	@GetMapping("/")
	String landing(Model model) {
		Conference conference = conferences.current();
		List<ScheduledTalk> talks = program.talks(conference);
		var speakers = lineup.speakers(conference);
		var featured = speakers.stream().sorted(Comparator.comparingInt(card -> {
			String username = card.speaker().githubUsername();
			int position = username == null ? -1 : FEATURED_SPEAKERS.indexOf(username);
			return position < 0 ? FEATURED_SPEAKERS.size() : position;
		})).limit(FEATURED).toList();
		var tracks = Arrays.stream(Track.values())
			.map(track -> new LandingPage.TrackSummary(track,
					talks.stream().filter(talk -> talk.submission().track() == track).count()))
			.toList();
		model.addAttribute("page", new LandingPage(conference,
				CfpBadge.of(conference, clock.instant(), properties.cfp().closingSoonDays()), featured, speakers.size(),
				tracks));
		return "pages/landing";
	}

}
