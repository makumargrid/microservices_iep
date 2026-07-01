package com.library.books.service;

import com.library.books.entity.BookEntity;
import com.library.books.exception.BookNotFoundException;
import com.library.books.exception.BookValidationException;
import com.library.books.repository.BookRepository;
import com.library.common.dto.BookDto;
import com.library.common.dto.CreateBookRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class BookService {

    private final BookRepository bookRepository;

    public BookService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    public BookDto createBook(CreateBookRequest request) {
        validate(request);
        if (bookRepository.findByIsbn(request.isbn()).isPresent()) {
            throw new BookValidationException("ISBN already exists");
        }
        return bookRepository.save(BookEntity.from(request)).toDto();
    }

    public BookDto updateBook(Long id, CreateBookRequest request) {
        validate(request);
        BookEntity entity = getEntity(id);
        entity.setIsbn(request.isbn().trim());
        entity.setTitle(request.title().trim());
        entity.setAuthor(request.author().trim());
        int diff = request.totalCopies() - entity.getTotalCopies();
        entity.setTotalCopies(request.totalCopies());
        entity.setAvailableCopies(Math.max(0, entity.getAvailableCopies() + diff));
        return bookRepository.save(entity).toDto();
    }

    public void deleteBook(Long id) {
        bookRepository.delete(getEntity(id));
    }

    public BookDto getBook(Long id) {
        return getEntity(id).toDto();
    }

    public Page<BookDto> getAllBooks(Pageable pageable) {
        return bookRepository.findAll(pageable).map(BookEntity::toDto);
    }

    public Page<BookDto> searchBooks(String query, Pageable pageable) {
        if (query == null || query.isBlank()) {
            return getAllBooks(pageable);
        }
        return bookRepository
                .findByTitleContainingIgnoreCaseOrAuthorContainingIgnoreCaseOrIsbnContainingIgnoreCase(query, query, query, pageable)
                .map(BookEntity::toDto);
    }

    public BookDto borrowBook(Long id) {
        BookEntity entity = getEntity(id);
        entity.decrementAvailableCopies();
        return bookRepository.save(entity).toDto();
    }

    public BookDto returnBook(Long id) {
        BookEntity entity = getEntity(id);
        entity.incrementAvailableCopies();
        return bookRepository.save(entity).toDto();
    }

    private BookEntity getEntity(Long id) {
        return bookRepository.findById(id).orElseThrow(() -> new BookNotFoundException(id));
    }

    private void validate(CreateBookRequest request) {
        if (request == null) {
            throw new BookValidationException("Book request cannot be null");
        }
        if (request.isbn() == null || request.isbn().isBlank()) {
            throw new BookValidationException("ISBN is required");
        }
        if (request.title() == null || request.title().isBlank()) {
            throw new BookValidationException("Title is required");
        }
        if (request.author() == null || request.author().isBlank()) {
            throw new BookValidationException("Author is required");
        }
        if (request.totalCopies() <= 0) {
            throw new BookValidationException("Total copies must be positive");
        }
    }
}
