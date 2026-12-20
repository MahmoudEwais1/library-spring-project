package com.library.library.dto;

public record BookRequest(String title, String isbn, Integer publishedYear,
                          Integer copies, Long authorId) {}
