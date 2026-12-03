package dev.yarradevdays.organizer;

import java.time.Clock;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

import dev.yarradevdays.YarraProperties;
import dev.yarradevdays.conference.CfpBadge;
import dev.yarradevdays.conference.Conference;
import dev.yarradevdays.conference.Conferences;
import dev.yarradevdays.github.GitHubSync;
import dev.yarradevdays.github.SyncResult;
import dev.yarradevdays.speaker.SpeakerRepository;
import dev.yarradevdays.submission.Status;
import dev.yarradevdays.submission.Submission;
import dev.yarradevdays.submission.SubmissionRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
class OrganizerController {

	private static final DateTimeFormatter SUBMITTED_ON = DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.US);

	private final Conferences conferences;

	private final SubmissionRepository submissions;

	private final SpeakerRepository speakers;

	private final YarraProperties properties;

	private final Clock clock;

	private final GitHubSync gitHubSync;

	OrganizerController(Conferences conferences, SubmissionRepository submissions, SpeakerRepository speakers,
			YarraProperties properties, Clock clock, GitHubSync gitHubSync) {
		this.conferences = conferences;
		this.submissions = submissions;
		this.speakers = speakers;
		this.properties = properties;
		this.clock = clock;
		this.gitHubSync = gitHubSync;
	}

	@GetMapping("/organizer")
	String dashboard(Model model) {
		Conference conference = conferences.current();
		Long id = conference.requireId();
		List<OrganizerDashboard.Count> counts = List.of(
				count(id, Status.SUBMITTED, "Need a decision"), count(id, Status.ACCEPTED, "Accepted"),
				count(id, Status.REJECTED, "Rejected"), count(id, Status.WITHDRAWN, "Withdrawn"));
		List<OrganizerDashboard.ToDecide> toDecide = submissions
			.findByConferenceIdAndStatusOrderBySubmittedAt(id, Status.SUBMITTED)
			.stream()
			.map(submission -> new OrganizerDashboard.ToDecide(submission,
					speakers.findById(submission.speakerId()).orElseThrow(),
					SUBMITTED_ON.format(submission.submittedAt().atZone(conference.zone()))))
			.toList();
		model.addAttribute("dashboard", new OrganizerDashboard(conference,
				CfpBadge.withTime(conference, clock.instant(), properties.cfp().closingSoonDays()), counts, toDecide));
		return "pages/organizer";
	}

	@PostMapping("/organizer/submissions/{id}/accept")
	String accept(@PathVariable Long id, RedirectAttributes redirect) {
		return decide(id, Status.ACCEPTED, "Accepted", redirect);
	}

	@PostMapping("/organizer/submissions/{id}/reject")
	String reject(@PathVariable Long id, RedirectAttributes redirect) {
		return decide(id, Status.REJECTED, "Rejected", redirect);
	}

	@PostMapping("/organizer/github/refresh")
	String refreshFromGitHub(@RequestParam SyncResult.Mode mode, RedirectAttributes redirect) {
		redirect.addFlashAttribute("sync", gitHubSync.refresh(mode));
		return "redirect:/organizer";
	}

	private String decide(Long id, Status decision, String verb, RedirectAttributes redirect) {
		Submission submission = submissions.findById(id)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
		if (submission.status() != Status.SUBMITTED) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "This talk already has a decision");
		}
		submissions.save(submission.decide(decision));
		redirect.addFlashAttribute("decided", verb + ": " + submission.title());
		return "redirect:/organizer";
	}

	private OrganizerDashboard.Count count(Long conferenceId, Status status, String label) {
		return new OrganizerDashboard.Count(status, label, submissions.countByConferenceIdAndStatus(conferenceId, status));
	}

}
