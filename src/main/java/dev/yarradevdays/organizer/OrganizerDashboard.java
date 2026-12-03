package dev.yarradevdays.organizer;

import java.util.List;

import dev.yarradevdays.conference.CfpBadge;
import dev.yarradevdays.conference.Conference;
import dev.yarradevdays.speaker.Speaker;
import dev.yarradevdays.submission.Status;
import dev.yarradevdays.submission.Submission;

public record OrganizerDashboard(Conference conference, CfpBadge cfp, List<Count> counts, List<ToDecide> toDecide) {

	public record Count(Status status, String label, long count) {
	}

	public record ToDecide(Submission submission, Speaker speaker, String submittedOn) {
	}

}
