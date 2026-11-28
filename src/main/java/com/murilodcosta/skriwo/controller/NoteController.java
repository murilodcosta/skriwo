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
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@RestController
@RequestMapping("/api/pads")
@Tag(name = "Pads", description = "Endpoints for reading, saving, and streaming real-time updates of pads (including nested subpages)")
public class NoteController {

    private static final String BASE_PATH = "/api/pads/";
    private static final String STREAM_SUFFIX = "/stream";

    private final NoteService noteService;

    public NoteController(NoteService noteService) {
        this.noteService = noteService;
    }

    @Operation(summary = "Subscribe to real-time pad updates (SSE)", description = "Opens a Server-Sent Events stream emitting 'pad-updated' events and periodic heartbeat pings.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "SSE stream opened"),
            @ApiResponse(responseCode = "400", description = "Invalid or reserved slug",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "429", description = "Rate limit exceeded",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = @Schema(implementation = ProblemDetail.class)))
    })
    @GetMapping(
            value = {
                    "/{slug}/stream",
                    "/{s1}/{s2}/stream",
                    "/{s1}/{s2}/{s3}/stream",
                    "/{s1}/{s2}/{s3}/{s4}/stream",
                    "/{s1}/{s2}/{s3}/{s4}/{s5}/stream"
            },
            produces = MediaType.TEXT_EVENT_STREAM_VALUE
    )
    public SseEmitter streamNoteUpdates(HttpServletRequest request) {
        String slug = extractStreamSlug(request);
        return noteService.subscribeToNoteStream(slug);
    }

    @Operation(summary = "Get a pad by slug", description = "Retrieves the current content, version, and subpages of a pad (supports nested paths up to 5 levels).")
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
    @GetMapping("/{*slug}")
    public NoteResponse getNoteBySlug(
            @Parameter(description = "URL-friendly pad slug (1 to 5 nested segments separated by '/')", example = "my-note")
            @PathVariable("slug") String slug
    ) {
        return noteService.getNoteBySlug(stripLeadingSlash(slug));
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
    @PutMapping("/{*slug}")
    public NoteResponse upsertNote(
            @Parameter(description = "URL-friendly pad slug (1 to 5 nested segments separated by '/')", example = "my-note")
            @PathVariable("slug") String slug,
            @Valid @RequestBody(required = false) UpdateNoteRequest request
    ) {
        return noteService.upsertNote(stripLeadingSlash(slug), request);
    }

    private String stripLeadingSlash(String raw) {
        if (raw == null) {
            return "";
        }
        return raw.startsWith("/") ? raw.substring(1) : raw;
    }

    private String extractStreamSlug(HttpServletRequest request) {
        String uri = request.getRequestURI();
        if (uri == null) {
            return "";
        }
        String path = uri;
        int baseIdx = path.indexOf(BASE_PATH);
        if (baseIdx >= 0) {
            path = path.substring(baseIdx + BASE_PATH.length());
        }
        if (path.endsWith(STREAM_SUFFIX)) {
            path = path.substring(0, path.length() - STREAM_SUFFIX.length());
        }
        return stripLeadingSlash(path);
    }
}
