package dev.yarradevdays.ask;

import jakarta.validation.constraints.Positive;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties("yarradev.ask")
record AskLimits(@Positive int perVisitorPerHour, @Positive int perDay) {
}
