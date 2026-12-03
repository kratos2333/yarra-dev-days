package dev.yarradevdays.security;

import org.jspecify.annotations.Nullable;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;

/** Request facts JTE templates need: the signed-in user and the CSRF token. */
public final class CurrentRequest {

	private CurrentRequest() {
	}

	public static @Nullable String username() {
		var authentication = SecurityContextHolder.getContext().getAuthentication();
		if (authentication == null || authentication instanceof AnonymousAuthenticationToken
				|| !authentication.isAuthenticated()) {
			return null;
		}
		return authentication.getName();
	}

	public static boolean hasRole(String role) {
		var authentication = SecurityContextHolder.getContext().getAuthentication();
		return authentication != null && authentication.getAuthorities()
			.stream()
			.anyMatch(authority -> ("ROLE_" + role).equals(authority.getAuthority()));
	}

	public static @Nullable CurrentUser user() {
		RequestAttributes attributes = RequestContextHolder.getRequestAttributes();
		if (attributes == null) {
			return null;
		}
		Object value = attributes.getAttribute(CurrentUserInterceptor.ATTRIBUTE, RequestAttributes.SCOPE_REQUEST);
		return value instanceof CurrentUser user ? user : null;
	}

	public static @Nullable CsrfToken csrf() {
		RequestAttributes attributes = RequestContextHolder.getRequestAttributes();
		if (attributes == null) {
			return null;
		}
		Object value = attributes.getAttribute(CsrfToken.class.getName(), RequestAttributes.SCOPE_REQUEST);
		return value instanceof CsrfToken token ? token : null;
	}

}
