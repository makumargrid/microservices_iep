package com.library.library.controller;

import com.library.common.dto.BorrowRequest;
import com.library.common.dto.LoanDto;
import com.library.common.dto.ReturnRequest;
import com.library.library.service.LibraryService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/library")
public class LibraryController {

    private final LibraryService libraryService;

    public LibraryController(LibraryService libraryService) {
        this.libraryService = libraryService;
    }

    @PostMapping("/borrow")
    public ResponseEntity<LoanDto> borrowBook(@RequestBody BorrowRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(libraryService.borrowBook(request));
    }

    @PostMapping("/return")
    public LoanDto returnBook(@RequestBody ReturnRequest request) {
        return libraryService.returnBook(request.loanId());
    }

    @GetMapping("/loans")
    public List<LoanDto> getAllLoans() {
        return libraryService.getAllLoans();
    }

    @GetMapping("/loans/{id}")
    public LoanDto getLoan(@PathVariable Long id) {
        return libraryService.getLoan(id);
    }
}
