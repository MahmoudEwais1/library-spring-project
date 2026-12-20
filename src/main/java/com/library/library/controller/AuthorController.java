package com.library.library.controller;

import com.library.library.dto.AuthorRequest;
import com.library.library.dto.AuthorResponse;
import com.library.library.dto.BookResponse;
import com.library.library.service.AuthorService;
import com.library.library.service.BookService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/authors")
@RequiredArgsConstructor
public class AuthorController {

    private final AuthorService service;

    private final BookService bookService;

    @GetMapping("/{id}/books")
    public List<BookResponse> getBooks(@PathVariable Long id) {
        return bookService.getByAuthor(id);
    }
    @GetMapping
    public List<AuthorResponse> getAll() { return service.getAll(); }

    @GetMapping("/{id}")
    public AuthorResponse getById(@PathVariable Long id) { return service.getById(id); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AuthorResponse create(@Valid @RequestBody AuthorRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    public AuthorResponse update(@PathVariable Long id, @Valid @RequestBody AuthorRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) { service.delete(id); }
}
