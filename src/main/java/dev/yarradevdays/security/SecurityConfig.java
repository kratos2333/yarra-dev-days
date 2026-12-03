package dev.yarradevdays.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.access.hierarchicalroles.RoleHierarchy;
import org.springframework.security.access.hierarchicalroles.RoleHierarchyImpl;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Secure by default. The public site is open. Everything else needs a role.
 * Demo accounts live in memory. There is no real account store.
 */
@Configuration(proxyBeanMethods = false)
class SecurityConfig {

	@Bean
	SecurityFilterChain securityFilterChain(HttpSecurity http) {
		http.authorizeHttpRequests(requests -> requests
			.requestMatchers("/css/**", "/js/**", "/images/**", "/favicon.svg", "/error").permitAll()
			.requestMatchers(HttpMethod.GET, "/", "/schedule", "/speakers", "/speakers/*", "/talks/*",
					"/code-of-conduct", "/contact", "/sponsorship", "/features")
			.permitAll()
			.requestMatchers(HttpMethod.GET, "/api/schedule", "/api/*/schedule", "/api/versions").permitAll()
			.requestMatchers(HttpMethod.POST, "/ask").permitAll()
			.requestMatchers(HttpMethod.DELETE, "/ask").permitAll()
			.requestMatchers(HttpMethod.GET, "/fake-github/**").permitAll()
			.requestMatchers("/cfp", "/my/**").hasRole("SPEAKER")
			.requestMatchers("/tickets/**").hasRole("ATTENDEE")
			.requestMatchers("/organizer/**").hasRole("ORGANIZER")
			.anyRequest().authenticated())
			.formLogin(form -> form.loginPage("/login").successHandler(new OrganizerLandsOnDashboard()).permitAll())
			.logout(logout -> logout.logoutSuccessUrl("/"));
		return http.build();
	}

	/** An organizer can do what a speaker and an attendee can. */
	@Bean
	RoleHierarchy roleHierarchy() {
		return RoleHierarchyImpl.withDefaultRolePrefix().role("ORGANIZER").implies("SPEAKER", "ATTENDEE").build();
	}

	@Bean
	UserDetailsService users() {
		PasswordEncoder encoder = PasswordEncoderFactories.createDelegatingPasswordEncoder();
		return new InMemoryUserDetailsManager(
				User.withUsername("nell").password(encoder.encode("nell")).roles("ORGANIZER").build(),
				User.withUsername("harperq").password(encoder.encode("harperq")).roles("SPEAKER").build(),
				User.withUsername("samira").password(encoder.encode("samira")).roles("ATTENDEE").build());
	}

}
