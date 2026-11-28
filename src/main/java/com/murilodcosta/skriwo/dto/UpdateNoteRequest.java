package com.murilodcosta.skriwo.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Payload for creating or updating a pad")
public record UpdateNoteRequest(
        @Schema(description = "Text content of the pad (maximum 200,000 characters)", example = "Hello Skriwo!")
        String content,

        @Schema(description = "Expected version for optimistic locking (null when creating a new pad)", example = "0", nullable = true)
        Long version,

        @Schema(description = "Client identifier used for SSE echo suppression", example = "a1b2c3d4", nullable = true)
        String clientId
) {
    public UpdateNoteRequest(String content) {
        this(content, null, null);
    }
}
