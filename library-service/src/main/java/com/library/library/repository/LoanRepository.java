package com.library.library.repository;

import com.library.library.entity.LoanEntity;
import com.library.library.entity.LoanStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LoanRepository extends JpaRepository<LoanEntity, Long> {

    List<LoanEntity> findByUserId(Long userId);

    List<LoanEntity> findByStatus(LoanStatus status);
}
