package com.library.library.service;

import com.library.library.dto.*;
import com.library.library.Entities.Author;
import com.library.library.exception.ConflictException;
import com.library.library.exception.ResourceNotFoundException;
import com.library.library.repository.AuthorRepository;
import com.library.library.repository.BookRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class AuthorService {

    private final AuthorRepository repository;
    private final BookRepository bookRepository;

    @Transactional(readOnly = true)
    public Author find(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Author " + id + " not found"));
    }

    @Transactional(readOnly = true)
    public List<AuthorResponse> getAll() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public AuthorResponse getById(Long id) {
        return toResponse(find(id));
    }

    public AuthorResponse create(AuthorRequest request) {
        Author author = new Author();
        author.setName(request.name());
        author.setCountry(request.country());
        return toResponse(repository.save(author));
    }

    public AuthorResponse update(Long id, AuthorRequest request) {
        Author author = find(id);
        author.setName(request.name());
        author.setCountry(request.country());
        return toResponse(repository.save(author));
    }

    public void delete(Long id) {
        Author author = find(id);
        if (bookRepository.existsByAuthorId(id)) {
            throw new ConflictException("Cannot delete author: books still reference this author");
        }
        repository.delete(author);
    }

    private AuthorResponse toResponse(Author a) {
        return new AuthorResponse(a.getId(), a.getName(), a.getCountry());
    }
}
