package dev.yarradevdays.api;

import java.net.URI;
import java.time.ZoneOffset;

import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.web.accept.StandardApiVersionDeprecationHandler;
import org.springframework.web.servlet.config.annotation.ApiVersionConfigurer;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Clients ask for a version in the path ({@code /api/v2/schedule}) or the
 * {@code API-Version} header. Resolvers run in registration order and the first
 * one that finds a version wins, so the path beats the header.
 */
@Configuration(proxyBeanMethods = false)
class ApiVersioningConfig implements WebMvcConfigurer {

	@Override
	public void configureApiVersioning(ApiVersionConfigurer configurer) {
		configurer.usePathSegment(1, path -> path.value().matches("/api/v\\d+/.*"))
			.useRequestHeader("API-Version")
			.setDeprecationHandler(deprecations());
	}

	private StandardApiVersionDeprecationHandler deprecations() {
		var handler = new StandardApiVersionDeprecationHandler();
		handler.configureVersion("1")
			.setDeprecationDate(ApiVersions.V1_DEPRECATED)
			.setSunsetDate(ApiVersions.V1_SUNSET.withZoneSameInstant(ZoneOffset.UTC))
			.setDeprecationLink(URI.create("/api/versions"), MediaType.APPLICATION_JSON)
			.setRequestPredicate(request -> request.getRequestURI().startsWith("/api/")
					&& !request.getRequestURI().equals("/api/versions"));
		return handler;
	}

}
