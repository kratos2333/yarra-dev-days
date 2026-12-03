package dev.yarradevdays.submission;

import java.util.Map;

import org.jspecify.annotations.Nullable;

/**
 * One thing a speaker has to fix before a talk can be submitted.
 *
 * @param field the form field, or null when it is about the whole submission
 * @param code a short machine-readable reason, such as TOO_SHORT
 * @param summary the line in the error box
 * @param detail the message under the field
 * @param facts extra numbers, such as the limit and the actual length
 */
public record Problem(@Nullable String field, String code, String summary, String detail, Map<String, Object> facts) {
}
