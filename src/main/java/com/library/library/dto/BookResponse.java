package com.library.library.dto;

public record BookResponse(Long id, String title, String isbn, Integer publishedYear,
                           Integer copies, Long authorId) {}
