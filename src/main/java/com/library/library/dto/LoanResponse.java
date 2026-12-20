package com.library.library.dto;

import com.library.library.Entities.Loan;
import java.time.LocalDate;

public record LoanResponse(Long id, Long bookId, Long memberId, LocalDate loanDate,
                           LocalDate dueDate, boolean returned) {
    public static LoanResponse from(Loan loan) {
        return new LoanResponse(loan.getId(), loan.getBook().getId(), loan.getMember().getId(),
                loan.getLoanDate(), loan.getDueDate(), loan.isReturned());
    }
}
