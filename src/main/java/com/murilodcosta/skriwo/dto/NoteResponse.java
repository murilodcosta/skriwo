package com.murilodcosta.skriwo.dto;

import com.murilodcosta.skriwo.entity.Note;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "Representation of a pad with its current content, optimistic lock version, and existing subpages")
public record NoteResponse(
        @Schema(description = "Normalized URL-friendly pad identifier (supports nested paths up to 5 levels)", example = "my-note/subpage")
        String slug,

        @Schema(description = "Plain text content of the pad", example = "Shopping list: milk, bread")
        String content,

        @Schema(description = "Current optimistic lock version of the pad", example = "0")
        Long version,

        @Schema(description = "Creation timestamp")
        LocalDateTime createdAt,

        @Schema(description = "Last update timestamp", nullable = true)
        LocalDateTime updatedAt,

        @Schema(description = "Slugs of existing subpages nested under this pad", example = "[\"my-note/subpage-1\", \"my-note/subpage-2\"]")
        List<String> subpages
) {
    public NoteResponse(
            String slug,
            String content,
            Long version,
            LocalDateTime createdAt,
            LocalDateTime updatedAt
    ) {
        this(slug, content, version, createdAt, updatedAt, List.of());
    }

    public static NoteResponse fromEntity(Note note) {
        return fromEntity(note, List.of());
    }

    public static NoteResponse fromEntity(Note note, List<String> subpages) {
        return new NoteResponse(
                note.getSlug(),
                note.getContent(),
                note.getVersion(),
                note.getCreatedAt(),
                note.getUpdatedAt(),
                subpages != null ? subpages : List.of()
        );
    }
}
