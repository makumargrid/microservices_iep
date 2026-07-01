package com.library.books.config;

import com.library.books.entity.BookEntity;
import com.library.books.repository.BookRepository;
import com.library.common.dto.CreateBookRequest;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BooksDataSeeder {

    @Bean
    CommandLineRunner seedBooks(BookRepository bookRepository) {
        return args -> {
            if (bookRepository.count() > 0) {
                return;
            }

            bookRepository.save(BookEntity.from(new CreateBookRequest("9780132350884", "Clean Code", "Robert C. Martin", 3)));
            bookRepository.save(BookEntity.from(new CreateBookRequest("9780134685991", "Effective Java", "Joshua Bloch", 2)));
            bookRepository.save(BookEntity.from(new CreateBookRequest("9780201633610", "Design Patterns", "Erich Gamma", 1)));
        };
    }
}
