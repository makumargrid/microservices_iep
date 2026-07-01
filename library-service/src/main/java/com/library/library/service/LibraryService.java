package com.library.library.service;

import com.library.common.dto.BookDto;
import com.library.common.dto.BorrowRequest;
import com.library.common.dto.LoanDto;
import com.library.common.dto.ReturnRequest;
import com.library.common.dto.UserDto;
import com.library.library.entity.LoanEntity;
import com.library.library.entity.LoanStatus;
import com.library.library.exception.LibraryResourceException;
import com.library.library.exception.LoanNotFoundException;
import com.library.library.repository.LoanRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.List;

@Service
@Transactional
public class LibraryService {

    private final LoanRepository loanRepository;
    private final RestTemplate restTemplate;
    private static final String USERS_SERVICE = "http://users-service";
    private static final String BOOKS_SERVICE = "http://books-service";

    public LibraryService(LoanRepository loanRepository, RestTemplate restTemplate) {
        this.loanRepository = loanRepository;
        this.restTemplate = restTemplate;
    }

    public LoanDto borrowBook(BorrowRequest request) {
        validate(request);

        UserDto user = getUser(request.userId());
        BookDto book = getBook(request.bookId());
        if (book.availableCopies() <= 0) {
            throw new LibraryResourceException("Book is not available");
        }

        postBookAction(BOOKS_SERVICE, request.bookId(), "/borrow");
        LoanEntity saved = loanRepository.save(new LoanEntity(user.id(), user.fullName(), book.id(), book.title()));
        return toDto(saved);
    }

    public LoanDto returnBook(Long loanId) {
        LoanEntity loan = loanRepository.findById(loanId).orElseThrow(() -> new LoanNotFoundException(loanId));
        if (loan.getStatus() == LoanStatus.RETURNED) {
            throw new LibraryResourceException("Loan is already returned");
        }

        postBookAction(BOOKS_SERVICE, loan.getBookId(), "/return");
        loan.markReturned();
        return toDto(loanRepository.save(loan));
    }

    public LoanDto getLoan(Long loanId) {
        return toDto(loanRepository.findById(loanId).orElseThrow(() -> new LoanNotFoundException(loanId)));
    }

    public Page<LoanDto> getAllLoans(Pageable pageable, Long userId, LoanStatus status) {
        Page<LoanEntity> loans;
        if (userId != null && status != null) {
            loans = loanRepository.findByUserIdAndStatus(userId, status, pageable);
        } else if (userId != null) {
            loans = loanRepository.findByUserId(userId, pageable);
        } else if (status != null) {
            loans = loanRepository.findByStatus(status, pageable);
        } else {
            loans = loanRepository.findAll(pageable);
        }
        return loans.map(this::toDto);
    }

    public List<LoanDto> getLoansForUser(Long userId) {
        return loanRepository.findByUserId(userId).stream().map(this::toDto).toList();
    }

    private UserDto getUser(Long userId) {
        try {
            return restTemplate.getForObject(USERS_SERVICE + "/api/users/{id}", UserDto.class, userId);
        } catch (RestClientException exception) {
            throw new LibraryResourceException("Unable to fetch user " + userId + ": " + exception.getMessage());
        }
    }

    private BookDto getBook(Long bookId) {
        try {
            return restTemplate.getForObject(BOOKS_SERVICE + "/api/books/{id}", BookDto.class, bookId);
        } catch (RestClientException exception) {
            throw new LibraryResourceException("Unable to fetch book " + bookId + ": " + exception.getMessage());
        }
    }

    private void postBookAction(String baseUrl, Long bookId, String actionPath) {
        try {
            ResponseEntity<BookDto> response = restTemplate.postForEntity(baseUrl + "/api/books/{id}" + actionPath, null, BookDto.class, bookId);
            if (!response.getStatusCode().is2xxSuccessful() || response.getBody() == null) {
                throw new LibraryResourceException("Downstream book update failed for book " + bookId);
            }
        } catch (RestClientException exception) {
            throw new LibraryResourceException("Unable to update book " + bookId + ": " + exception.getMessage());
        }
    }

    private void validate(BorrowRequest request) {
        if (request == null) {
            throw new LibraryResourceException("Borrow request cannot be null");
        }
        if (request.userId() == null) {
            throw new LibraryResourceException("User id is required");
        }
        if (request.bookId() == null) {
            throw new LibraryResourceException("Book id is required");
        }
    }

    private LoanDto toDto(LoanEntity entity) {
        return new LoanDto(
                entity.getId(),
                entity.getUserId(),
                entity.getBookId(),
                entity.getUserName(),
                entity.getBookTitle(),
                entity.getStatus().name(),
                entity.getBorrowedAt(),
                entity.getReturnedAt()
        );
    }
}
