package dev.yarradevdays.speaker;

import java.util.Map;
import java.util.Optional;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/**
 * The speaker attached to the current login. Speakers sign in with their GitHub username.
 * The organizer login {@code nell} is linked to Mira Ellison's profile so she can submit too.
 */
@Component
public class SignedInSpeaker {

	private static final Map<String, String> GITHUB_USERNAMES = Map.of("nell", "mirae");

	private final SpeakerRepository speakers;

	SignedInSpeaker(SpeakerRepository speakers) {
		this.speakers = speakers;
	}

	public Speaker get() {
		return find().orElseThrow(() -> new IllegalStateException("The logged-in user has no speaker profile"));
	}

	public Optional<Speaker> find() {
		var authentication = SecurityContextHolder.getContext().getAuthentication();
		if (authentication == null || authentication instanceof AnonymousAuthenticationToken) {
			return Optional.empty();
		}
		String username = authentication.getName();
		return speakers.findByGithubUsername(GITHUB_USERNAMES.getOrDefault(username, username));
	}

}
