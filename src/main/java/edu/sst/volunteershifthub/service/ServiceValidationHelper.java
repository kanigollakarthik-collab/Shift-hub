package edu.sst.volunteershifthub.service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Shared input validation and tag normalization helpers for Lab 02 services.
 */
final class ServiceValidationHelper {

    private ServiceValidationHelper() {
    }

    static void requireNonNullBody(Object request, String resourceName) {
        if (request == null) {
            throw new IllegalArgumentException(resourceName + " request body must not be null");
        }
    }

    static void requireValidId(Long id, String label) {
        if (id == null) {
            throw new IllegalArgumentException(label + " must not be null");
        }
    }

    static String requireNonBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Field '" + fieldName + "' must not be blank");
        }
        return value.trim();
    }

    static String requireValidEmail(String rawEmail) {
        String trimmed = requireNonBlank(rawEmail, "email");
        int atIndex = trimmed.indexOf('@');
        int lastAtIndex = trimmed.lastIndexOf('@');
        boolean hasWhitespace = trimmed.chars().anyMatch(Character::isWhitespace);
        if (hasWhitespace || atIndex <= 0 || atIndex != lastAtIndex || atIndex >= trimmed.length() - 1) {
            throw new IllegalArgumentException("Field 'email' must be a valid email address");
        }
        String domain = trimmed.substring(atIndex + 1);
        int dotIndex = domain.indexOf('.');
        if (dotIndex <= 0 || domain.endsWith(".") || domain.contains("..")) {
            throw new IllegalArgumentException("Field 'email' must be a valid email address");
        }
        return trimmed;
    }

    static Set<String> normalizeTags(List<String> rawTags, String fieldName) {
        Set<String> normalized = new LinkedHashSet<>();
        if (rawTags == null || rawTags.isEmpty()) {
            return normalized;
        }
        Set<String> seenLower = new HashSet<>();
        for (String tag : rawTags) {
            if (tag == null || tag.isBlank()) {
                throw new IllegalArgumentException("Entries in '" + fieldName + "' must not be blank");
            }
            String trimmed = tag.trim();
            String lower = trimmed.toLowerCase(Locale.ROOT);
            if (seenLower.add(lower)) {
                normalized.add(trimmed);
            }
        }
        return normalized;
    }

    static List<String> toOrderedList(Set<String> tags) {
        return tags == null ? List.of() : new ArrayList<>(tags);
    }
}
