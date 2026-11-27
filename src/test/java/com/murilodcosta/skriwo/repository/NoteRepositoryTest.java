package com.murilodcosta.skriwo.repository;

import com.murilodcosta.skriwo.config.TestcontainersConfiguration;
import com.murilodcosta.skriwo.entity.Note;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(TestcontainersConfiguration.class)
class NoteRepositoryTest {

    @Autowired
    private NoteRepository noteRepository;

    @Autowired
    private TestEntityManager entityManager;

    @BeforeEach
    void setUp() {
        noteRepository.deleteAll();
    }

    @Test
    @DisplayName("Should find a note by slug when it exists")
    void shouldFindNoteBySlugWhenExists() {
        Note note = new Note("my-note", "Sample content");
        entityManager.persistAndFlush(note);

        Optional<Note> found = noteRepository.findBySlug("my-note");

        assertThat(found).isPresent();
        assertThat(found.get().getSlug()).isEqualTo("my-note");
        assertThat(found.get().getContent()).isEqualTo("Sample content");
        assertThat(found.get().getVersion()).isEqualTo(0L);
        assertThat(found.get().getCreatedAt()).isNotNull();
    }

    @Test
    @DisplayName("Should return empty Optional when slug does not exist")
    void shouldReturnEmptyWhenSlugNotFound() {
        Optional<Note> found = noteRepository.findBySlug("non-existent");

        assertThat(found).isEmpty();
    }

    @Test
    @DisplayName("Should save a new note with createdAt and initial version 0 populated")
    void shouldSaveNewNote() {
        Note note = new Note("shopping-list", "Eggs, Milk, Bread");
        Note savedNote = noteRepository.saveAndFlush(note);

        assertThat(savedNote.getId()).isNotNull();
        assertThat(savedNote.getSlug()).isEqualTo("shopping-list");
        assertThat(savedNote.getContent()).isEqualTo("Eggs, Milk, Bread");
        assertThat(savedNote.getVersion()).isEqualTo(0L);
        assertThat(savedNote.getCreatedAt()).isNotNull();
    }

    @Test
    @DisplayName("Should update an existing note, populate updatedAt, and increment @Version in PostgreSQL")
    void shouldUpdateNoteContentAndIncrementVersion() {
        Note note = new Note("project-notes", "Initial version");
        Note savedNote = noteRepository.saveAndFlush(note);
        assertThat(savedNote.getVersion()).isEqualTo(0L);

        savedNote.setContent("Updated version");
        Note updatedNote = noteRepository.saveAndFlush(savedNote);

        assertThat(updatedNote.getContent()).isEqualTo("Updated version");
        assertThat(updatedNote.getVersion()).isEqualTo(1L);
        assertThat(updatedNote.getUpdatedAt()).isNotNull();
    }

    @Test
    @DisplayName("Should enforce uniqueness on slug column")
    void shouldThrowExceptionWhenDuplicateSlug() {
        Note first = new Note("duplicate-test", "First content");
        entityManager.persistAndFlush(first);

        Note second = new Note("duplicate-test", "Second content");

        assertThatThrownBy(() -> {
            noteRepository.saveAndFlush(second);
        }).isInstanceOf(DataIntegrityViolationException.class);
    }
}
