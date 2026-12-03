package dev.yarradevdays.schedule;

import org.jspecify.annotations.Nullable;

import org.springframework.data.annotation.Id;

/** An extra presenter. The submission's owner stays the first speaker. */
public record CoSpeaker(@Id @Nullable Long id, Long submissionId, Long speakerId) {
}
