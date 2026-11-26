package com.murilodcosta.skriwo.exception;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler exceptionHandler;

    @BeforeEach
    void setUp() {
        exceptionHandler = new GlobalExceptionHandler();
    }

    @Test
    @DisplayName("Should return 404 ProblemDetail for NoteNotFoundException")
    void shouldHandleNoteNotFoundException() {
        NoteNotFoundException exception = new NoteNotFoundException("Note not found with slug: test");

        ProblemDetail problemDetail = exceptionHandler.handleNoteNotFoundException(exception);

        assertThat(problemDetail).isNotNull();
        assertThat(problemDetail.getStatus()).isEqualTo(HttpStatus.NOT_FOUND.value());
        assertThat(problemDetail.getTitle()).isEqualTo("Note Not Found");
        assertThat(problemDetail.getDetail()).isEqualTo("Note not found with slug: test");
        assertThat(problemDetail.getProperties()).containsKey("timestamp");
    }

    @Test
    @DisplayName("Should return 400 ProblemDetail for InvalidSlugException")
    void shouldHandleInvalidSlugException() {
        InvalidSlugException exception = new InvalidSlugException("The slug 'api' is reserved and cannot be used.");

        ProblemDetail problemDetail = exceptionHandler.handleInvalidSlugException(exception);

        assertThat(problemDetail).isNotNull();
        assertThat(problemDetail.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST.value());
        assertThat(problemDetail.getTitle()).isEqualTo("Invalid Slug");
        assertThat(problemDetail.getDetail()).isEqualTo("The slug 'api' is reserved and cannot be used.");
        assertThat(problemDetail.getProperties()).containsKey("timestamp");
    }

    @Test
    @DisplayName("Should return 409 ProblemDetail with current version and content for VersionConflictException")
    void shouldHandleVersionConflictException() {
        VersionConflictException exception = new VersionConflictException(5L, "Current text in server");

        ProblemDetail problemDetail = exceptionHandler.handleVersionConflictException(exception);

        assertThat(problemDetail).isNotNull();
        assertThat(problemDetail.getStatus()).isEqualTo(HttpStatus.CONFLICT.value());
        assertThat(problemDetail.getTitle()).isEqualTo("Version Conflict");
        assertThat(problemDetail.getProperties()).containsEntry("currentVersion", 5L);
        assertThat(problemDetail.getProperties()).containsEntry("currentContent", "Current text in server");
        assertThat(problemDetail.getProperties()).containsKey("timestamp");
    }

    @Test
    @DisplayName("Should return 409 ProblemDetail for ObjectOptimisticLockingFailureException")
    void shouldHandleOptimisticLockingFailureException() {
        ObjectOptimisticLockingFailureException exception = new ObjectOptimisticLockingFailureException("Note", 1L);

        ProblemDetail problemDetail = exceptionHandler.handleOptimisticLockingFailureException(exception);

        assertThat(problemDetail).isNotNull();
        assertThat(problemDetail.getStatus()).isEqualTo(HttpStatus.CONFLICT.value());
        assertThat(problemDetail.getTitle()).isEqualTo("Version Conflict");
        assertThat(problemDetail.getDetail()).contains("Concurrent modification conflict");
        assertThat(problemDetail.getProperties()).containsKey("timestamp");
    }

    @Test
    @DisplayName("Should return 413 ProblemDetail for PayloadTooLargeException")
    void shouldHandlePayloadTooLargeException() {
        PayloadTooLargeException exception = new PayloadTooLargeException("Pad content exceeds maximum allowed limit of 200,000 characters (200 KB)");

        ProblemDetail problemDetail = exceptionHandler.handlePayloadTooLargeException(exception);

        assertThat(problemDetail).isNotNull();
        assertThat(problemDetail.getStatus()).isEqualTo(HttpStatus.PAYLOAD_TOO_LARGE.value());
        assertThat(problemDetail.getTitle()).isEqualTo("Payload Too Large");
        assertThat(problemDetail.getDetail()).isEqualTo("Pad content exceeds maximum allowed limit of 200,000 characters (200 KB)");
        assertThat(problemDetail.getProperties()).containsKey("timestamp");
    }

    @Test
    @DisplayName("Should return 429 ProblemDetail with Retry-After header for RateLimitExceededException")
    void shouldHandleRateLimitExceededException() {
        RateLimitExceededException exception = new RateLimitExceededException(15L);

        ResponseEntity<ProblemDetail> response = exceptionHandler.handleRateLimitExceededException(exception);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.TOO_MANY_REQUESTS);
        assertThat(response.getHeaders().getFirst(HttpHeaders.RETRY_AFTER)).isEqualTo("15");

        ProblemDetail problemDetail = response.getBody();
        assertThat(problemDetail).isNotNull();
        assertThat(problemDetail.getStatus()).isEqualTo(HttpStatus.TOO_MANY_REQUESTS.value());
        assertThat(problemDetail.getTitle()).isEqualTo("Too Many Requests");
        assertThat(problemDetail.getProperties()).containsEntry("retryAfterSeconds", 15L);
        assertThat(problemDetail.getProperties()).containsKey("timestamp");
    }

    @Test
    @DisplayName("Should return 400 ProblemDetail with field errors for MethodArgumentNotValidException")
    @SuppressWarnings("unchecked")
    void shouldHandleValidationException() {
        MethodArgumentNotValidException exception = mock(MethodArgumentNotValidException.class);
        BindingResult bindingResult = mock(BindingResult.class);

        FieldError fieldError = new FieldError("updateNoteRequest", "content", "Content cannot exceed 100,000 characters");
        when(bindingResult.getFieldErrors()).thenReturn(List.of(fieldError));
        when(exception.getBindingResult()).thenReturn(bindingResult);

        ProblemDetail problemDetail = exceptionHandler.handleValidationException(exception);

        assertThat(problemDetail).isNotNull();
        assertThat(problemDetail.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST.value());
        assertThat(problemDetail.getTitle()).isEqualTo("Bad Request");

        Map<String, String> errors = (Map<String, String>) problemDetail.getProperties().get("errors");
        assertThat(errors).containsEntry("content", "Content cannot exceed 100,000 characters");
    }

    @Test
    @DisplayName("Should return 500 ProblemDetail for generic Exception")
    void shouldHandleGenericException() {
        Exception exception = new RuntimeException("Database timeout");

        ProblemDetail problemDetail = exceptionHandler.handleGenericException(exception);

        assertThat(problemDetail).isNotNull();
        assertThat(problemDetail.getStatus()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR.value());
        assertThat(problemDetail.getTitle()).isEqualTo("Internal Server Error");
        assertThat(problemDetail.getDetail()).isEqualTo("An unexpected error occurred");
        assertThat(problemDetail.getProperties()).containsKey("timestamp");
    }
}
