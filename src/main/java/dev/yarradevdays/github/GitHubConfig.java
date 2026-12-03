package dev.yarradevdays.github;

import org.springframework.context.annotation.Configuration;
import org.springframework.resilience.annotation.EnableResilientMethods;
import org.springframework.web.service.registry.ImportHttpServices;

/**
 * Registers the GitHub HTTP interface. Boot builds the client from
 * {@code spring.http.serviceclient.github}. {@code @EnableResilientMethods}
 * turns on {@code @Retryable} and {@code @ConcurrencyLimit}.
 */
@Configuration(proxyBeanMethods = false)
@ImportHttpServices(group = "github", types = GitHub.class)
@EnableResilientMethods
class GitHubConfig {
}
