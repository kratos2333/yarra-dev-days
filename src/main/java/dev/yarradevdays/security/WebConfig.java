package dev.yarradevdays.security;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration(proxyBeanMethods = false)
class WebConfig implements WebMvcConfigurer {

	private final CurrentUserInterceptor currentUser;

	WebConfig(CurrentUserInterceptor currentUser) {
		this.currentUser = currentUser;
	}

	@Override
	public void addInterceptors(InterceptorRegistry registry) {
		registry.addInterceptor(currentUser)
			.excludePathPatterns("/css/**", "/js/**", "/images/**", "/favicon.svg", "/api/**", "/fake-github/**");
	}

}
