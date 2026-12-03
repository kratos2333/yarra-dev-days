package dev.yarradevdays.security;

import dev.yarradevdays.speaker.SignedInSpeaker;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/** Resolves the signed-in user once per request so every page can render the same nav. */
@Component
class CurrentUserInterceptor implements HandlerInterceptor {

	static final String ATTRIBUTE = CurrentUser.class.getName();

	private final SignedInSpeaker signedIn;

	CurrentUserInterceptor(SignedInSpeaker signedIn) {
		this.signedIn = signedIn;
	}

	@Override
	public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
		String username = CurrentRequest.username();
		if (username != null) {
			CurrentUser user = signedIn.find()
				.map(speaker -> new CurrentUser(String.valueOf(speaker.githubUsername()), speaker.avatarUrl(),
						speaker.initials(), true))
				.orElseGet(() -> new CurrentUser(username, null, username.substring(0, 1).toUpperCase(), false));
			request.setAttribute(ATTRIBUTE, user);
		}
		return true;
	}

}
