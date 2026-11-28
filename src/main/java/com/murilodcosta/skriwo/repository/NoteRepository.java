package com.murilodcosta.skriwo.repository;

import com.murilodcosta.skriwo.entity.Note;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface NoteRepository extends JpaRepository<Note, Long> {

    Optional<Note> findBySlug(String slug);

    @Query("SELECT n.slug FROM Note n WHERE n.slug LIKE CONCAT(:prefix, '%') ORDER BY n.slug ASC")
    List<String> findSubpageSlugsByPrefix(@Param("prefix") String prefix);
}
