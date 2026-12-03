package dev.yarradevdays.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.jspecify.annotations.Nullable;

import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.SavedRequestAwareAuthenticationSuccessHandler;

/** Organizers land on the dashboard. Everyone else returns to the page they asked for, or home. */
class OrganizerLandsOnDashboard extends SavedRequestAwareAuthenticationSuccessHandler {

	@Override
	protected String determineTargetUrl(HttpServletRequest request, HttpServletResponse response,
			@Nullable Authentication authentication) {
		boolean organizer = authentication != null && authentication.getAuthorities()
			.stream()
			.anyMatch(authority -> "ROLE_ORGANIZER".equals(authority.getAuthority()));
		return organizer ? "/organizer" : super.determineTargetUrl(request, response, authentication);
	}

}
