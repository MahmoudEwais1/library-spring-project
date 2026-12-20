package com.library.library.repository;

import com.library.library.Entities.Loan;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface LoanRepository extends JpaRepository<Loan, Long> {
    long countByBookIdAndReturnedFalse(Long bookId);

    boolean existsByBookId(Long bookId);

    boolean existsByBookIdAndMemberIdAndReturnedFalse(Long bookId, Long memberId);

    boolean existsByMemberId(Long memberId);

    List<Loan> findByMemberIdOrderByIdAsc(Long memberId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select l from Loan l where l.id = :id")
    Optional<Loan> findForUpdate(@Param("id") Long id);
}
