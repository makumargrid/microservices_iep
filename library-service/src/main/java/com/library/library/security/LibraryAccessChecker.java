package com.library.library.security;

import com.library.common.dto.LoanDto;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

@Component("libraryAccessChecker")
public class LibraryAccessChecker {

    public boolean isAdmin(Authentication authentication) {
        return authentication != null
                && authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch("ROLE_ADMIN"::equals);
    }

    public Long currentUserId(Authentication authentication) {
        if (authentication == null || authentication.getPrincipal() == null) {
            return null;
        }
        if (authentication.getPrincipal() instanceof Jwt jwt) {
            Object claim = jwt.getClaims().get("userId");
            if (claim != null) {
                return Long.valueOf(String.valueOf(claim));
            }
        }
        return null;
    }

    public boolean canBorrow(Authentication authentication, Long requestedUserId) {
        if (isAdmin(authentication)) {
            return true;
        }
        Long currentUserId = currentUserId(authentication);
        return currentUserId != null && currentUserId.equals(requestedUserId);
    }

    public boolean canAccessLoan(Authentication authentication, LoanDto loan) {
        if (loan == null) {
            return false;
        }
        return isAdmin(authentication) || canBorrow(authentication, loan.userId());
    }
}
