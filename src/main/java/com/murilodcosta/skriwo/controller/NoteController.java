package com.murilodcosta.skriwo.controller;

import com.murilodcosta.skriwo.dto.NoteResponse;
import com.murilodcosta.skriwo.dto.UpdateNoteRequest;
import com.murilodcosta.skriwo.service.NoteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@RestController
@RequestMapping("/api/pads")
@Tag(name = "Pads", description = "Endpoints for reading, saving, and streaming real-time updates of pads")
public class NoteController {

    private final NoteService noteService;

    public NoteController(NoteService noteService) {
        this.noteService = noteService;
    }

    @Operation(summary = "Get a pad by slug", description = "Retrieves the current content and version of an existing pad.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Pad found",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = NoteResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid or reserved slug",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Pad not found",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "429", description = "Rate limit exceeded",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = @Schema(implementation = ProblemDetail.class)))
    })
    @GetMapping("/{slug}")
    public NoteResponse getNoteBySlug(
            @Parameter(description = "URL-friendly pad slug (1-64 alphanumeric characters or hyphens)", example = "my-note")
            @PathVariable String slug
    ) {
        return noteService.getNoteBySlug(slug);
    }

    @Operation(summary = "Create or update a pad", description = "Creates a new pad if it does not exist, or updates an existing pad when the expected version matches.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Pad created or updated",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = NoteResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid or reserved slug",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "409", description = "Optimistic lock version conflict",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "413", description = "Pad content exceeds 200 KB limit",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "429", description = "Rate limit exceeded",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PutMapping("/{slug}")
    public NoteResponse upsertNote(
            @Parameter(description = "URL-friendly pad slug (1-64 alphanumeric characters or hyphens)", example = "my-note")
            @PathVariable String slug,
            @Valid @RequestBody(required = false) UpdateNoteRequest request
    ) {
        return noteService.upsertNote(slug, request);
    }

    @Operation(summary = "Subscribe to real-time pad updates (SSE)", description = "Opens a Server-Sent Events stream emitting 'pad-updated' events and periodic heartbeat pings.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "SSE stream opened"),
            @ApiResponse(responseCode = "400", description = "Invalid or reserved slug",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "429", description = "Rate limit exceeded",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = @Schema(implementation = ProblemDetail.class)))
    })
    @GetMapping(value = "/{slug}/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter streamNoteUpdates(
            @Parameter(description = "URL-friendly pad slug (1-64 alphanumeric characters or hyphens)", example = "my-note")
            @PathVariable String slug
    ) {
        return noteService.subscribeToNoteStream(slug);
    }
}
