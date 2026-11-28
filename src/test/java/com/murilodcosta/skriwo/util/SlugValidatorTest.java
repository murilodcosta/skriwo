package com.murilodcosta.skriwo.util;

import com.murilodcosta.skriwo.exception.InvalidSlugException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SlugValidatorTest {

    @Test
    @DisplayName("Should validate and return simple valid slug")
    void shouldValidateSimpleSlug() {
        String result = SlugValidator.validate("my-note");
        assertThat(result).isEqualTo("my-note");
    }

    @Test
    @DisplayName("Should validate single character slug")
    void shouldValidateSingleCharSlug() {
        assertThat(SlugValidator.validate("a")).isEqualTo("a");
        assertThat(SlugValidator.validate("9")).isEqualTo("9");
    }

    @Test
    @DisplayName("Should validate nested multi-segment slugs up to 5 levels")
    void shouldValidateNestedSlugs() {
        assertThat(SlugValidator.validate("teste/teste2")).isEqualTo("teste/teste2");
        assertThat(SlugValidator.validate("/Projeto/Backend_API/Tarefas/")).isEqualTo("projeto/backend-api/tarefas");
        assertThat(SlugValidator.validate("a/b/c/d/e")).isEqualTo("a/b/c/d/e");
    }

    @Test
    @DisplayName("Should reject nested slugs exceeding 5 hierarchy levels")
    void shouldRejectSlugsExceedingMaxDepth() {
        assertThatThrownBy(() -> SlugValidator.validate("a/b/c/d/e/f"))
                .isInstanceOf(InvalidSlugException.class)
                .hasMessageContaining("cannot exceed 5 nested levels");
    }

    @Test
    @DisplayName("Should normalize slug with spaces, uppercase, underscores and extra hyphens")
    void shouldNormalizeSlug() {
        assertThat(SlugValidator.validate("  Hello World  ")).isEqualTo("hello-world");
        assertThat(SlugValidator.validate("my_note_name")).isEqualTo("my-note-name");
        assertThat(SlugValidator.validate("note---with---hyphens")).isEqualTo("note-with-hyphens");
        assertThat(SlugValidator.validate("-trimmed-hyphens-")).isEqualTo("trimmed-hyphens");
    }

    @Test
    @DisplayName("Should validate exactly 64 characters slug")
    void shouldValidateMax64CharsSlug() {
        String exact64Chars = "a".repeat(64);
        assertThat(SlugValidator.validate(exact64Chars)).isEqualTo(exact64Chars);
    }

    @Test
    @DisplayName("Should reject slug exceeding 64 characters")
    void shouldRejectSlugExceeding64Chars() {
        String oversized = "a".repeat(65);
        assertThatThrownBy(() -> SlugValidator.validate(oversized))
                .isInstanceOf(InvalidSlugException.class)
                .hasMessageContaining("Slugs must contain only lowercase alphanumeric characters and hyphens (up to 64 characters)");
    }

    @ParameterizedTest
    @ValueSource(strings = {"api", "actuator", "assets", "r", "admin", "static", "health", "stream", "legal", "privacy"})
    @DisplayName("Should reject reserved slug keywords")
    void shouldRejectReservedKeywords(String reserved) {
        assertThatThrownBy(() -> SlugValidator.validate(reserved))
                .isInstanceOf(InvalidSlugException.class)
                .hasMessage("The slug '" + reserved + "' is reserved and cannot be used.");
    }

    @Test
    @DisplayName("Should reject reserved keyword even inside a nested slug segment")
    void shouldRejectReservedKeywordInNestedSegment() {
        assertThatThrownBy(() -> SlugValidator.validate("teste/stream"))
                .isInstanceOf(InvalidSlugException.class)
                .hasMessage("The slug 'stream' is reserved and cannot be used.");
    }

    @Test
    @DisplayName("Should reject reserved slug even when provided with uppercase and spaces")
    void shouldRejectNormalizedReservedKeyword() {
        assertThatThrownBy(() -> SlugValidator.validate("  ACTUATOR  "))
                .isInstanceOf(InvalidSlugException.class)
                .hasMessage("The slug 'actuator' is reserved and cannot be used.");
    }

    @ParameterizedTest
    @ValueSource(strings = {"invalid//path", "note@123", "hello.world", "coração", "pad#tag", "pad!alert"})
    @DisplayName("Should reject slugs with empty segments or forbidden characters")
    void shouldRejectSpecialCharacters(String invalidSlug) {
        assertThatThrownBy(() -> SlugValidator.validate(invalidSlug))
                .isInstanceOf(InvalidSlugException.class);
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   ", "---", "--", "///", "/ /"})
    @DisplayName("Should reject blank or hyphen-only slugs")
    void shouldRejectBlankOrHyphenOnlySlugs(String blankSlug) {
        assertThatThrownBy(() -> SlugValidator.validate(blankSlug))
                .isInstanceOf(InvalidSlugException.class);
    }

    @Test
    @DisplayName("Should reject null slug")
    void shouldRejectNullSlug() {
        assertThatThrownBy(() -> SlugValidator.validate(null))
                .isInstanceOf(InvalidSlugException.class);
    }

    @Test
    @DisplayName("isValid should return true for valid and false for invalid")
    void shouldReturnCorrectBooleanForIsValid() {
        assertThat(SlugValidator.isValid("valid-slug")).isTrue();
        assertThat(SlugValidator.isValid("teste/teste2")).isTrue();
        assertThat(SlugValidator.isValid("api")).isFalse();
        assertThat(SlugValidator.isValid("invalid//slug")).isFalse();
        assertThat(SlugValidator.isValid("")).isFalse();
        assertThat(SlugValidator.isValid(null)).isFalse();
    }
}
