package com.library.library.dto;

import jakarta.validation.constraints.*;

public record BookRequest(
        @NotBlank(message = "title is required") String title,
        @NotBlank(message = "isbn is required") String isbn,
        @NotNull(message = "publishedYear is required")
        @Min(value = 1450, message = "publishedYear must be >= 1450")
        @Max(value = 2100, message = "publishedYear must be <= 2100") Integer publishedYear,
        @NotNull(message = "copies is required")
        @Min(value = 1, message = "copies must be at least 1") Integer copies,
        @NotNull(message = "authorId is required") Long authorId) {}
