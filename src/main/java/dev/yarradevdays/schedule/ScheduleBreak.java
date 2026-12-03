package dev.yarradevdays.schedule;

import java.time.Instant;

import org.jspecify.annotations.Nullable;

import org.springframework.data.annotation.Id;

public record ScheduleBreak(@Id @Nullable Long id, Long conferenceId, String label, Instant startsAt, Instant endsAt) {
}
