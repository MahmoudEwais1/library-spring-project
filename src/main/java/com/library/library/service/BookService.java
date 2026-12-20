package com.library.library.service;

import com.library.library.Entities.Author;
import com.library.library.Entities.Book;
import com.library.library.dto.BookRequest;
import com.library.library.dto.BookResponse;
import com.library.library.exception.ConflictException;
import com.library.library.exception.ResourceNotFoundException;
import com.library.library.repository.BookRepository;
import com.library.library.repository.LoanRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class BookService {

    private final BookRepository repository;
    private final AuthorService authorService;
    private final LoanRepository loanRepository;

    @Transactional(readOnly = true)
    public Book find(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book " + id + " not found"));
    }

    @Transactional(readOnly = true)
    public List<BookResponse> getAll() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }
    @Transactional(readOnly = true)
    public List<BookResponse> getByAuthor(Long authorId) {
        authorService.find(authorId);
        return repository.findByAuthorId(authorId).stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public BookResponse getById(Long id) { return toResponse(find(id)); }

    public BookResponse create(BookRequest r) {
        Author author = authorService.find(r.authorId());
        if (repository.existsByIsbn(r.isbn())) {
            throw new ConflictException("Book with ISBN " + r.isbn() + " already exists");
        }
        Book book = new Book();
        apply(book, r, author);
        return toResponse(repository.save(book));
    }

    public BookResponse update(Long id, BookRequest r) {
        Book book = find(id);
        Author author = authorService.find(r.authorId());
        if (repository.existsByIsbnAndIdNot(r.isbn(), id)) {
            throw new ConflictException("Book with ISBN " + r.isbn() + " already exists");
        }
        apply(book, r, author);
        return toResponse(repository.save(book));
    }

    public void delete(Long id) {
        Book book = find(id);
        if (loanRepository.existsByBookId(id)) {
            throw new ConflictException("Cannot delete book: loans still reference this book");
        }
        repository.delete(book);
        repository.flush();
    }

    private void apply(Book b, BookRequest r, Author author) {
        b.setTitle(r.title());
        b.setIsbn(r.isbn());
        b.setPublishedYear(r.publishedYear());
        b.setCopies(r.copies());
        b.setAuthor(author);
    }

    BookResponse toResponse(Book b) {
        return new BookResponse(b.getId(), b.getTitle(), b.getIsbn(),
                b.getPublishedYear(), b.getCopies(), b.getAuthor().getId());
    }
}
