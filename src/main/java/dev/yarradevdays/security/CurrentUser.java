package dev.yarradevdays.security;

import org.jspecify.annotations.Nullable;

/** Who is logged in, as the navigation shows them. */
public record CurrentUser(String name, @Nullable String avatarUrl, String initials, boolean speaker) {
}
