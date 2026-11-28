package com.murilodcosta.skriwo.dto;

import com.murilodcosta.skriwo.entity.Note;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

@Schema(description = "Representation of a pad with its current content and optimistic lock version")
public record NoteResponse(
        @Schema(description = "Normalized URL-friendly pad identifier", example = "my-note")
        String slug,

        @Schema(description = "Plain text content of the pad", example = "Shopping list: milk, bread")
        String content,

        @Schema(description = "Current optimistic lock version of the pad", example = "0")
        Long version,

        @Schema(description = "Creation timestamp")
        LocalDateTime createdAt,

        @Schema(description = "Last update timestamp", nullable = true)
        LocalDateTime updatedAt
) {
    public static NoteResponse fromEntity(Note note) {
        return new NoteResponse(
                note.getSlug(),
                note.getContent(),
                note.getVersion(),
                note.getCreatedAt(),
                note.getUpdatedAt()
        );
    }
}
