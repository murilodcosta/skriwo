package com.murilodcosta.skriwo.integration;

import com.murilodcosta.skriwo.config.TestcontainersConfiguration;
import com.murilodcosta.skriwo.repository.NoteRepository;
import com.murilodcosta.skriwo.service.NoteService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class NoteIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private NoteRepository noteRepository;

    @BeforeEach
    void setUp() {
        noteRepository.deleteAll();
    }

    @Test
    @DisplayName("Should create a new note with version 0 and retrieve it from PostgreSQL")
    void shouldCreateAndRetrieveNoteEndToEnd() throws Exception {
        mockMvc.perform(get("/api/pads/e2e-note"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));

        mockMvc.perform(put("/api/pads/e2e-note")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"content\":\"Initial E2E content\",\"clientId\":\"client-a\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.slug").value("e2e-note"))
                .andExpect(jsonPath("$.content").value("Initial E2E content"))
                .andExpect(jsonPath("$.version").value(0));

        mockMvc.perform(get("/api/pads/e2e-note"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.slug").value("e2e-note"))
                .andExpect(jsonPath("$.content").value("Initial E2E content"))
                .andExpect(jsonPath("$.version").value(0));
    }

    @Test
    @DisplayName("Should update an existing note and increment its version in PostgreSQL")
    void shouldUpdateNoteAndIncrementVersionInDatabase() throws Exception {
        mockMvc.perform(put("/api/pads/update-note")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"content\":\"Version 0 text\",\"clientId\":\"client-a\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.version").value(0));

        mockMvc.perform(put("/api/pads/update-note")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"content\":\"Version 1 text\",\"version\":0,\"clientId\":\"client-a\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.slug").value("update-note"))
                .andExpect(jsonPath("$.content").value("Version 1 text"))
                .andExpect(jsonPath("$.version").value(1));

        var savedInDb = noteRepository.findBySlug("update-note");
        assertThat(savedInDb).isPresent();
        assertThat(savedInDb.get().getContent()).isEqualTo("Version 1 text");
        assertThat(savedInDb.get().getVersion()).isEqualTo(1L);
    }

    @Test
    @DisplayName("Should return 409 Conflict with current server version and content when updating with stale version")
    void shouldReturn409ConflictWhenUpdatingWithStaleVersion() throws Exception {
        // Create note (v0)
        mockMvc.perform(put("/api/pads/conflict-note")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"content\":\"Initial v0\",\"clientId\":\"client-a\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.version").value(0));

        // Client A updates to v1
        mockMvc.perform(put("/api/pads/conflict-note")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"content\":\"Updated by Client A (v1)\",\"version\":0,\"clientId\":\"client-a\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.version").value(1));

        // Client B tries to save using stale version 0
        mockMvc.perform(put("/api/pads/conflict-note")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"content\":\"Stale edit from Client B\",\"version\":0,\"clientId\":\"client-b\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.title").value("Version Conflict"))
                .andExpect(jsonPath("$.currentVersion").value(1))
                .andExpect(jsonPath("$.currentContent").value("Updated by Client A (v1)"));

        // Verify database still preserves Client A's v1 content
        mockMvc.perform(get("/api/pads/conflict-note"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").value("Updated by Client A (v1)"))
                .andExpect(jsonPath("$.version").value(1));
    }

    @Test
    @DisplayName("Should return 400 Bad Request when slug is reserved or invalid")
    void shouldReturn400BadRequestForInvalidOrReservedSlug() throws Exception {
        mockMvc.perform(put("/api/pads/api")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"content\":\"Should not be allowed\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.title").value("Invalid Slug"));

        mockMvc.perform(get("/api/pads/actuator"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.title").value("Invalid Slug"));
    }

    @Test
    @DisplayName("Should return 413 Payload Too Large when content exceeds 200 KB and not persist in database")
    void shouldReturn413PayloadTooLargeWhenContentExceeds200KB() throws Exception {
        String oversized = "a".repeat(NoteService.MAX_CONTENT_LENGTH + 1);

        mockMvc.perform(put("/api/pads/huge-note")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"content\":\"" + oversized + "\"}"))
                .andExpect(status().isPayloadTooLarge())
                .andExpect(jsonPath("$.status").value(413))
                .andExpect(jsonPath("$.title").value("Payload Too Large"));

        assertThat(noteRepository.findBySlug("huge-note")).isEmpty();
    }

    @Test
    @DisplayName("Should broadcast 'pad-updated' SSE event to two subscribed clients when pad is updated")
    void shouldBroadcastSseUpdateToTwoConnectedClients() throws Exception {
        MvcResult client1Stream = mockMvc.perform(get("/api/pads/sse-room/stream"))
                .andExpect(status().isOk())
                .andReturn();

        MvcResult client2Stream = mockMvc.perform(get("/api/pads/sse-room/stream"))
                .andExpect(status().isOk())
                .andReturn();

        mockMvc.perform(put("/api/pads/sse-room")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"content\":\"Broadcast message to both clients\",\"clientId\":\"client-sender\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.version").value(0));

        String client1Events = client1Stream.getResponse().getContentAsString();
        String client2Events = client2Stream.getResponse().getContentAsString();

        for (String ssePayload : new String[]{client1Events, client2Events}) {
            assertThat(ssePayload)
                    .contains("event:pad-updated")
                    .contains("\"content\":\"Broadcast message to both clients\"")
                    .contains("\"version\":0")
                    .contains("\"clientId\":\"client-sender\"");
        }
    }

    @Test
    @DisplayName("GET /v3/api-docs should expose OpenAPI 3 specification for Skriwo API")
    void shouldExposeOpenApiContractAtV3ApiDocs() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.info.title").value("Skriwo API"))
                .andExpect(jsonPath("$.paths['/api/pads/{slug}']").exists())
                .andExpect(jsonPath("$.paths['/api/pads/{slug}/stream']").exists())
                .andExpect(jsonPath("$.components.schemas.NoteResponse").exists())
                .andExpect(jsonPath("$.components.schemas.UpdateNoteRequest").exists());
    }

    @Test
    @DisplayName("Should create nested subpages and list them in parent NoteResponse")
    void shouldCreateNestedSubpagesAndListInParent() throws Exception {
        mockMvc.perform(put("/api/pads/teste")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"content\":\"Root page\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.slug").value("teste"));

        mockMvc.perform(put("/api/pads/teste/teste2")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"content\":\"Subpage 2\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.slug").value("teste/teste2"));

        mockMvc.perform(put("/api/pads/teste/reuniao")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"content\":\"Subpage reuniao\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.slug").value("teste/reuniao"));

        mockMvc.perform(get("/api/pads/teste"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.slug").value("teste"))
                .andExpect(jsonPath("$.subpages[0]").value("teste/reuniao"))
                .andExpect(jsonPath("$.subpages[1]").value("teste/teste2"));
    }
}
