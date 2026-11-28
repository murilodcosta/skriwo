package com.murilodcosta.skriwo.exception;

import lombok.Getter;

import java.util.List;

@Getter
public class NoteNotFoundException extends RuntimeException {

    private final List<String> subpages;

    public NoteNotFoundException(String message) {
        this(message, List.of());
    }

    public NoteNotFoundException(String message, List<String> subpages) {
        super(message);
        this.subpages = subpages != null ? subpages : List.of();
    }
}
