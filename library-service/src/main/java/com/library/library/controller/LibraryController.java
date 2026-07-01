package com.library.library.controller;

import com.library.common.dto.BorrowRequest;
import com.library.common.dto.LoanDto;
import com.library.common.dto.ReturnRequest;
import com.library.library.entity.LoanStatus;
import com.library.library.security.LibraryAccessChecker;
import com.library.library.service.LibraryService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/library")
public class LibraryController {

    private final LibraryService libraryService;
    private final LibraryAccessChecker libraryAccessChecker;

    public LibraryController(LibraryService libraryService, LibraryAccessChecker libraryAccessChecker) {
        this.libraryService = libraryService;
        this.libraryAccessChecker = libraryAccessChecker;
    }

    @PostMapping("/borrow")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<LoanDto> borrowBook(Authentication authentication, @RequestBody BorrowRequest request) {
        if (!libraryAccessChecker.canBorrow(authentication, request.userId())) {
            throw new AccessDeniedException("You can only borrow books for your own user record");
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(libraryService.borrowBook(request));
    }

    @PostMapping("/return")
    @PreAuthorize("isAuthenticated()")
    public LoanDto returnBook(@RequestBody ReturnRequest request, Authentication authentication) {
        LoanDto loan = libraryService.getLoan(request.loanId());
        if (!libraryAccessChecker.canAccessLoan(authentication, loan)) {
            throw new AccessDeniedException("You can only return your own loans");
        }
        return libraryService.returnBook(request.loanId());
    }

    @GetMapping("/loans")
    @PreAuthorize("isAuthenticated()")
    public Page<LoanDto> getAllLoans(
            Authentication authentication,
            Pageable pageable,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) String status
    ) {
        LoanStatus loanStatus = status == null || status.isBlank() ? null : LoanStatus.valueOf(status.toUpperCase());
        Long effectiveUserId = userId;
        if (!libraryAccessChecker.isAdmin(authentication)) {
            Long currentUserId = libraryAccessChecker.currentUserId(authentication);
            if (currentUserId == null) {
                throw new AccessDeniedException("Invalid authenticated user");
            }
            if (effectiveUserId != null && !effectiveUserId.equals(currentUserId)) {
                throw new AccessDeniedException("You can only view your own loans");
            }
            effectiveUserId = currentUserId;
        }
        return libraryService.getAllLoans(pageable, effectiveUserId, loanStatus);
    }

    @GetMapping("/loans/{id}")
    @PreAuthorize("isAuthenticated()")
    public LoanDto getLoan(Authentication authentication, @PathVariable Long id) {
        LoanDto loan = libraryService.getLoan(id);
        if (!libraryAccessChecker.canAccessLoan(authentication, loan)) {
            throw new AccessDeniedException("You can only view your own loans");
        }
        return loan;
    }
}
