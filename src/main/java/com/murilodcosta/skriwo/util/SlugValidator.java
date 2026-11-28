package com.murilodcosta.skriwo.util;

import com.murilodcosta.skriwo.exception.InvalidSlugException;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

public final class SlugValidator {

    public static final int MAX_DEPTH = 5;

    private static final Pattern SEGMENT_PATTERN =
            Pattern.compile("^[a-z0-9](?:[a-z0-9-]{0,62}[a-z0-9])?$");

    private static final Set<String> RESERVED_SLUGS =
            Set.of("api", "actuator", "assets", "r", "admin", "static", "health", "stream", "legal", "privacy");

    private SlugValidator() {
        // Prevent instantiation
    }

    /**
     * Normalizes a single slug segment:
     * - Trims whitespace
     * - Converts to lowercase
     * - Replaces spaces and underscores with hyphens
     * - Collapses consecutive hyphens
     * - Strips leading and trailing hyphens
     */
    private static String normalizeSegment(String rawSegment) {
        if (rawSegment == null) {
            return "";
        }
        String normalized = rawSegment.trim().toLowerCase();
        normalized = normalized.replace('_', '-').replace(' ', '-');
        normalized = normalized.replaceAll("-{2,}", "-");
        normalized = normalized.replaceAll("^-+", "").replaceAll("-+$", "");
        return normalized;
    }

    /**
     * Normalizes a hierarchical slug (e.g. "Teste 1 / Sub_Pagina" -> "teste-1/sub-pagina").
     * Preserves empty middle segments (e.g. "a//b") so validate() can reject malformed paths.
     */
    public static String normalize(String rawSlug) {
        if (rawSlug == null) {
            return "";
        }
        String trimmed = rawSlug.trim().replaceAll("^/+|/+$", "");
        if (trimmed.isEmpty()) {
            return "";
        }

        String[] rawSegments = trimmed.split("/", -1);
        List<String> normalizedSegments = new ArrayList<>(rawSegments.length);
        for (String seg : rawSegments) {
            normalizedSegments.add(normalizeSegment(seg));
        }
        return String.join("/", normalizedSegments);
    }

    /**
     * Validates whether a (potentially multi-segment) slug conforms to:
     * - 1 to 5 hierarchy levels separated by '/'
     * - 1 to 64 lowercase alphanumeric or hyphen chars per segment
     * - No reserved system keywords in any segment
     *
     * @param rawSlug the raw slug provided by the user
     * @return the normalized valid slug
     * @throws InvalidSlugException if the slug is invalid or reserved
     */
    public static String validate(String rawSlug) {
        String normalized = normalize(rawSlug);

        if (normalized.isEmpty()) {
            throw new InvalidSlugException(
                    "Invalid slug: '" + (rawSlug != null ? rawSlug : "") +
                    "'. Slugs must contain only lowercase alphanumeric characters and hyphens (up to 64 characters), and cannot start or end with a hyphen."
            );
        }

        String[] segments = normalized.split("/", -1);
        if (segments.length > MAX_DEPTH) {
            throw new InvalidSlugException(
                    "Invalid slug: '" + rawSlug + "'. Slugs cannot exceed " + MAX_DEPTH + " nested levels."
            );
        }

        for (String segment : segments) {
            if (segment.isEmpty() || !SEGMENT_PATTERN.matcher(segment).matches()) {
                throw new InvalidSlugException(
                        "Invalid slug: '" + (rawSlug != null ? rawSlug : "") +
                        "'. Slugs must contain only lowercase alphanumeric characters and hyphens (up to 64 characters), and cannot start or end with a hyphen."
                );
            }
            if (RESERVED_SLUGS.contains(segment)) {
                throw new InvalidSlugException("The slug '" + segment + "' is reserved and cannot be used.");
            }
        }

        return normalized;
    }

    /**
     * Checks if a raw slug is valid without throwing an exception.
     */
    public static boolean isValid(String rawSlug) {
        try {
            validate(rawSlug);
            return true;
        } catch (InvalidSlugException e) {
            return false;
        }
    }
}
