package com.example.library.dto;

public record BookResponse(
        Long id,
        String title,
        String isbn,
        Integer publishYear,
        Integer totalCopies,
        Integer availableCopies,
        Long authorId,
        String authorName) {
}
