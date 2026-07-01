package com.library.library.client;

import com.library.common.dto.BookDto;
import com.library.common.dto.UserDto;
import com.library.library.exception.LibraryResourceException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

@Component
public class LibraryDownstreamClient {

    private static final String USERS_SERVICE = "http://users-service";
    private static final String BOOKS_SERVICE = "http://books-service";

    private final RestTemplate restTemplate;

    public LibraryDownstreamClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @Retry(name = "usersService")
    @CircuitBreaker(name = "usersService", fallbackMethod = "fetchUserFallback")
    public UserDto fetchUser(Long userId) {
        try {
            UserDto user = restTemplate.getForObject(USERS_SERVICE + "/api/users/{id}", UserDto.class, userId);
            if (user == null) {
                throw new LibraryResourceException("User response was empty for user " + userId);
            }
            return user;
        } catch (RestClientException exception) {
            throw new LibraryResourceException("Unable to fetch user " + userId + ": " + exception.getMessage());
        }
    }

    @Retry(name = "booksService")
    @CircuitBreaker(name = "booksService", fallbackMethod = "fetchBookFallback")
    public BookDto fetchBook(Long bookId) {
        try {
            BookDto book = restTemplate.getForObject(BOOKS_SERVICE + "/api/books/{id}", BookDto.class, bookId);
            if (book == null) {
                throw new LibraryResourceException("Book response was empty for book " + bookId);
            }
            return book;
        } catch (RestClientException exception) {
            throw new LibraryResourceException("Unable to fetch book " + bookId + ": " + exception.getMessage());
        }
    }

    @Retry(name = "booksService")
    @CircuitBreaker(name = "booksService", fallbackMethod = "updateBookFallback")
    public BookDto updateBookAvailability(Long bookId, String actionPath) {
        try {
            ResponseEntity<BookDto> response = restTemplate.postForEntity(
                    BOOKS_SERVICE + "/api/books/{id}" + actionPath,
                    null,
                    BookDto.class,
                    bookId
            );
            if (!response.getStatusCode().is2xxSuccessful() || response.getBody() == null) {
                throw new LibraryResourceException("Downstream book update failed for book " + bookId);
            }
            return response.getBody();
        } catch (RestClientException exception) {
            throw new LibraryResourceException("Unable to update book " + bookId + ": " + exception.getMessage());
        }
    }

    private UserDto fetchUserFallback(Long userId, Throwable throwable) {
        throw new LibraryResourceException("Users service is unavailable for user " + userId + ": " + throwable.getMessage(), throwable);
    }

    private BookDto fetchBookFallback(Long bookId, Throwable throwable) {
        throw new LibraryResourceException("Books service is unavailable for book " + bookId + ": " + throwable.getMessage(), throwable);
    }

    private BookDto updateBookFallback(Long bookId, String actionPath, Throwable throwable) {
        throw new LibraryResourceException(
                "Books service is unavailable while " + actionPath + " book " + bookId + ": " + throwable.getMessage(),
                throwable
        );
    }
}
