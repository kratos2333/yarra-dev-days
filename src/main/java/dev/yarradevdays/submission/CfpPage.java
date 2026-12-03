package dev.yarradevdays.submission;

import java.util.List;

import dev.yarradevdays.conference.Cfp;
import dev.yarradevdays.conference.CfpBadge;
import dev.yarradevdays.conference.Conference;
import dev.yarradevdays.speaker.Speaker;

import org.jspecify.annotations.Nullable;

public record CfpPage(
		Conference conference,
		CfpBadge badge,
		Speaker me,
		TalkForm form,
		List<Problem> problems,
		List<FormatOption> formats,
		long mySubmissions,
		int maxSubmissions,
		String closedAt,
		String replyBy) {

	public @Nullable Problem problem(String field) {
		return problems.stream().filter(p -> field.equals(p.field())).findFirst().orElse(null);
	}

	public boolean open() {
		return badge.cfp() == Cfp.OPEN;
	}

	public record FormatOption(Format format, String blurb) {
	}

}
